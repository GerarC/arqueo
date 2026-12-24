package io.github.gerarc.arqueo.application.importing.usecase;

import io.github.gerarc.arqueo.domain.statement.model.ParserInfo;
import io.github.gerarc.arqueo.domain.statement.api.GetParserRevisionServicePort;
import io.github.gerarc.arqueo.application.importing.model.DocumentReading;
import io.github.gerarc.arqueo.application.importing.model.ReadDocument;
import io.github.gerarc.arqueo.application.importing.model.UnreadDocument;
import io.github.gerarc.arqueo.application.importing.service.DocumentReader;
import io.github.gerarc.arqueo.application.importing.service.FailureRecorder;
import io.github.gerarc.arqueo.application.importing.service.ImportLog;
import io.github.gerarc.arqueo.application.importing.service.ImportNotifier;
import io.github.gerarc.arqueo.application.importing.service.StatementStorage;
import io.github.gerarc.arqueo.application.importing.utils.ShortHash;
import io.github.gerarc.arqueo.domain.importing.api.ImportStatementsServicePort;
import io.github.gerarc.arqueo.domain.importing.model.AlreadyImported;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;
import io.github.gerarc.arqueo.domain.importing.model.ImportProgressListener;
import io.github.gerarc.arqueo.domain.importing.model.ImportReport;
import io.github.gerarc.arqueo.domain.importing.model.ImportRequest;
import io.github.gerarc.arqueo.domain.importing.model.Imported;
import io.github.gerarc.arqueo.domain.importing.model.KnownDocument;
import io.github.gerarc.arqueo.domain.importing.model.ReadAgain;
import io.github.gerarc.arqueo.domain.importing.model.SourceFile;
import io.github.gerarc.arqueo.domain.importing.model.SourceFileKind;
import io.github.gerarc.arqueo.domain.importing.model.Unsupported;
import io.github.gerarc.arqueo.domain.importing.model.UnsupportedReason;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentCommandPort;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentFileSource;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;

import java.util.Objects;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static io.github.gerarc.arqueo.application.importing.utils.constants.ImportStatementsUseCaseConstants.*;

/**
 * Imports statement PDFs one file at a time and idempotently by file hash.
 *
 * <p>It never touches the file system (the {@link DocumentFileSource} does) and never prints or logs
 * document content: what happened to each file travels in the report as codes and parameters.
 */
public final class ImportStatementsUseCase implements ImportStatementsServicePort {

    private final System.Logger log = System.getLogger(ImportStatementsUseCase.class.getName());

    private final DocumentFileSource files;
    private final DocumentCommandPort documents;
    private final GetParserRevisionServicePort revisions;
    private final DocumentReader reader;
    private final StatementStorage storage;
    private final FailureRecorder failures;
    private final ImportNotifier notifier;
    private final ImportLog importLog;

    public ImportStatementsUseCase(DocumentFileSource files, DocumentCommandPort documents,
            GetParserRevisionServicePort revisions, DocumentReader reader, StatementStorage storage,
            FailureRecorder failures, ImportNotifier notifier, ImportLog importLog) {
        this.files = files;
        this.documents = documents;
        this.revisions = Objects.requireNonNull(revisions, "revisions");
        this.reader = reader;
        this.storage = storage;
        this.failures = failures;
        this.notifier = notifier;
        this.importLog = importLog;
    }

    @Override
    public ImportReport importStatements(ImportRequest request) {
        Set<String> seen = new HashSet<>();
        List<FileImportResult> results = new ArrayList<>();
        List<SourceFile> listed = files.list(request.sources());
        ImportProgressListener listener = request.listener();
        importLog.started(listed.size(), request.sources().size());
        long batchStart = System.nanoTime();
        notifier.started(listener, listed.size());
        int number = 0;
        for (SourceFile file : listed) {
            number++;
            long fileStart = System.nanoTime();
            FileImportResult result = file.sha256().isPresent() && !seen.add(file.sha256().get())
                    ? new AlreadyImported(file.sha256().get())
                    : importFile(file, request.readAgain());
            results.add(result);
            notifier.announce(result);
            importLog.fileFinished(number, listed.size(), result, fileStart);
            notifier.fileFinished(listener, number, file.path(), result);
        }
        if (results.stream().anyMatch(Imported.class::isInstance)) {
            notifier.statementsStored();
        }
        importLog.finished(results, batchStart);
        ImportReport report = new ImportReport(results);
        notifier.ended(report);
        return report;
    }

    private FileImportResult importFile(SourceFile file, boolean readAgain) {
        Optional<String> sha = file.sha256();
        if (file.kind() != SourceFileKind.PDF) {
            sha.ifPresent(hash -> failures.reject(hash, DocumentStatus.UNSUPPORTED, NOT_A_PDF_CODE, Map.of()));
            return new Unsupported(sha, UnsupportedReason.NOT_A_PDF);
        }
        Optional<KnownDocument> outdated = Optional.empty();
        if (sha.isPresent()) {
            Optional<KnownDocument> known = documents.findBySha256(sha.get());
            if (known.isPresent() && known.get().status() == DocumentStatus.IMPORTED) {
                // without something new to learn the file is not even opened
                if (!readAgain || !hasNewData(known.get())) {
                    return new AlreadyImported(sha.get());
                }
                outdated = known;
            }
        }

        DocumentReading reading = reader.read(file);
        return switch (reading) {
            case UnreadDocument unread -> unread.result();
            case ReadDocument read -> outdated.isPresent() ? replace(outdated.get(), read) : store(read);
        };
    }

    private boolean hasNewData(KnownDocument known) {
        return known.parserId().map(id -> revisions.getParserRevision(id) > known.parserRevision()).orElse(false);
    }

    /** Nothing changes unless the new reading reconciles, comes from the same parser and has the same movements. */
    private FileImportResult replace(KnownDocument known, ReadDocument read) {
        String sha256 = known.sha256();
        ParserInfo parser = read.parser();
        if (!known.parserId().equals(Optional.of(parser.id())) || !broken(read.statements()).isEmpty()) {
            return failures.failed(STAGE_RECONCILE, parser.id(), Optional.of(sha256), NOT_RECONCILED, Map.of());
        }
        if (!storage.replaceIfSameMovements(known, parser, read.statements())) {
            return failures.failed(STAGE_RECONCILE, parser.id(), Optional.of(sha256), MOVEMENTS_DIFFER, Map.of());
        }
        return new ReadAgain(sha256, parser.id());
    }

    /**
     * All or nothing per document: if one statement (one currency section) does not reconcile, the whole document
     * fails and nothing is stored.
     */
    private FileImportResult store(ReadDocument read) {
        ParserInfo parser = read.parser();
        List<Statement> broken = broken(read.statements());
        if (!broken.isEmpty()) {
            log.log(System.Logger.Level.WARNING, "File {0}: {1} of {2} statements do not reconcile ({3})",
                    ShortHash.of(read.sha256()), broken.size(), read.statements().size(),
                    broken.stream().map(statement -> statement.getClass().getSimpleName()).distinct().toList());
            return failures.failed(STAGE_RECONCILE, parser.id(), Optional.of(read.sha256()), NOT_RECONCILED,
                    Map.of());
        }
        return storage.save(read.sha256(), parser.id(), parser.revision(), read.statements());
    }

    private static List<Statement> broken(List<Statement> statements) {
        return statements.stream()
                .filter(statement -> statement.reconciliation() == ReconciliationStatus.NOT_RECONCILED).toList();
    }
}
