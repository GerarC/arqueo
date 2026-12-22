package io.github.gerarc.arqueo.application.importing.usecase;

import io.github.gerarc.arqueo.domain.importing.model.ReadAgain;
import io.github.gerarc.arqueo.application.importing.utils.OverlapCheck;
import io.github.gerarc.arqueo.application.importing.utils.ProtectedPdfOpener;
import io.github.gerarc.arqueo.application.importing.utils.StatementParserRegistry;
import io.github.gerarc.arqueo.domain.classification.api.ApplyClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.model.ApplyResult;
import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfTextExtractor;
import io.github.gerarc.arqueo.domain.importing.api.ImportStatementsServicePort;
import io.github.gerarc.arqueo.domain.importing.model.*;
import io.github.gerarc.arqueo.domain.importing.model.AlreadyImported;
import io.github.gerarc.arqueo.domain.importing.model.DocumentImport;
import io.github.gerarc.arqueo.domain.importing.model.DocumentIssue;
import io.github.gerarc.arqueo.domain.importing.model.DocumentRejection;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.model.Failed;
import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;
import io.github.gerarc.arqueo.domain.importing.model.ImportCounts;
import io.github.gerarc.arqueo.domain.importing.model.ImportEnded;
import io.github.gerarc.arqueo.domain.importing.model.ImportProgressListener;
import io.github.gerarc.arqueo.domain.importing.model.ImportReport;
import io.github.gerarc.arqueo.domain.importing.model.ImportRequest;
import io.github.gerarc.arqueo.domain.importing.model.Imported;
import io.github.gerarc.arqueo.domain.importing.model.ImportedStatement;
import io.github.gerarc.arqueo.domain.importing.model.KnownDocument;
import io.github.gerarc.arqueo.domain.importing.model.OverlappingStatement;
import io.github.gerarc.arqueo.domain.importing.model.SourceFile;
import io.github.gerarc.arqueo.domain.importing.model.SourceFileKind;
import io.github.gerarc.arqueo.domain.importing.model.StatementImportedEvent;
import io.github.gerarc.arqueo.domain.importing.model.StatementRejectedEvent;
import io.github.gerarc.arqueo.domain.importing.model.Unsupported;
import io.github.gerarc.arqueo.domain.importing.model.UnsupportedReason;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentCommandPort;
import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentFileSource;
import io.github.gerarc.arqueo.domain.importing.utils.FailureParams;
import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.exception.UnsupportedStatementException;
import io.github.gerarc.arqueo.domain.statement.model.MovementKey;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.domain.statement.utils.MovementKeys;
import io.github.gerarc.arqueo.domain.transfer.api.DetectInternalTransfersServicePort;

import java.util.*;

import static io.github.gerarc.arqueo.application.importing.utils.constants.ImportStatementsUseCaseConstants.*;

/**
 * Imports statement PDFs one file at a time and idempotently by file hash.
 *
 * <p>It never touches the file system (the {@link DocumentFileSource} does) and never prints or logs
 * anything: what happened to each file travels in the report as codes and parameters.
 */
public final class ImportStatementsUseCase implements ImportStatementsServicePort {

    private final System.Logger log = System.getLogger(ImportStatementsUseCase.class.getName());

    private final DocumentFileSource files;
    private final PdfTextExtractor extractor;
    private final PdfPasswordProvider passwords;
    private final StatementParserRegistry registry;
    private final DocumentCommandPort documents;
    private final ClockPort clock;
    private final DetectInternalTransfersServicePort transferDetection;
    private final ApplyClassificationRulesServicePort classification;
    private final EventPublisherPort events;

    /** Without classification rules: nothing is classified after the batch. */
    public ImportStatementsUseCase(
            DocumentFileSource files,
            PdfTextExtractor extractor,
            PdfPasswordProvider passwords,
            StatementParserRegistry registry,
            DocumentCommandPort documents,
            ClockPort clock,
            DetectInternalTransfersServicePort transferDetection) {
        this(files, extractor, passwords, registry, documents, clock, transferDetection,
                () -> new ApplyResult(0, 0, 0));
    }

    public ImportStatementsUseCase(
            DocumentFileSource files,
            PdfTextExtractor extractor,
            PdfPasswordProvider passwords,
            StatementParserRegistry registry,
            DocumentCommandPort documents,
            ClockPort clock,
            DetectInternalTransfersServicePort transferDetection,
            ApplyClassificationRulesServicePort classification) {
        this(files, extractor, passwords, registry, documents, clock, transferDetection, classification,
                EventPublisherPort.none());
    }

    /** @param events told once per import, at the end; a failure there never fails the import */
    public ImportStatementsUseCase(
            DocumentFileSource files,
            PdfTextExtractor extractor,
            PdfPasswordProvider passwords,
            StatementParserRegistry registry,
            DocumentCommandPort documents,
            ClockPort clock,
            DetectInternalTransfersServicePort transferDetection,
            ApplyClassificationRulesServicePort classification,
            EventPublisherPort events) {
        this.files = files;
        this.extractor = extractor;
        this.passwords = passwords;
        this.registry = registry;
        this.documents = documents;
        this.clock = clock;
        this.transferDetection = transferDetection;
        this.classification = classification;
        this.events = events;
    }

    @Override
    public ImportReport importStatements(ImportRequest request) {
        Set<String> seen = new HashSet<>();
        List<FileImportResult> results = new ArrayList<>();
        List<SourceFile> listed = files.list(request.sources());
        ImportProgressListener listener = request.listener();
        log.log(System.Logger.Level.INFO, "Import started: {0} files found in {1} sources", listed.size(),
                request.sources().size());
        long batchStart = System.nanoTime();
        notifyListener(() -> listener.started(listed.size()));
        int position = 0;
        for (SourceFile file : listed) {
            position++;
            long fileStart = System.nanoTime();
            FileImportResult result;
            if (file.sha256().isPresent() && !seen.add(file.sha256().get())) {
                result = new AlreadyImported(file.sha256().get());
            } else {
                result = importFile(file, request.readAgain());
            }
            results.add(result);
            announce(result);
            logOutcome(position, listed.size(), result, millisSince(fileStart));
            int number = position;
            notifyListener(() -> listener.fileFinished(number, file.path(), result));
        }
        if (results.stream().anyMatch(Imported.class::isInstance)) {
            detectTransfers();
            classify();
        }
        logSummary(results, millisSince(batchStart));
        ImportReport report = new ImportReport(results);
        try {
            events.publish(new ImportEnded(report));
        } catch (RuntimeException e) {
            log.log(System.Logger.Level.WARNING, "An import listener failed", e);
        }
        return report;
    }

    /** Tells plugins what happened to one file; a failing listener never stops the batch. */
    private void announce(FileImportResult result) {
        try {
            switch (result) {
                case Imported imported -> events.publish(new StatementImportedEvent(
                        imported.account().institution().code(), imported.period().from(), imported.period().to(),
                        imported.newMovements()));
                case Failed failed -> events.publish(new StatementRejectedEvent(failed.code()));
                case Unsupported _ -> events.publish(new StatementRejectedEvent(NO_PARSER_CODE));
                default -> {
                }
            }
        } catch (RuntimeException e) {
            log.log(System.Logger.Level.WARNING, "An import listener failed", e);
        }
    }

    private static String sha8Of(FileImportResult result) {
        Optional<String> sha = switch (result) {
            case Failed failed -> failed.sha256();
            case Unsupported unsupported -> unsupported.sha256();
            case AlreadyImported already -> Optional.of(already.sha256());
            case ReadAgain again -> Optional.of(again.sha256());
            case Imported imported -> Optional.of(imported.sha256());
            default -> Optional.empty();
        };
        return sha.map(ImportStatementsUseCase::sha8).orElse("none");
    }

    private static long millisSince(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000;
    }

    /** One line per file that did something; files already in the store are logged at DEBUG and counted at the end. */
    private void logOutcome(int number, int total, FileImportResult result, long millis) {
        String sha8 = sha8Of(result);
        switch (result) {
            case Imported imported -> log.log(System.Logger.Level.INFO,
                    "File {0}/{1} ({2}) imported by {3}: {4} {5}, period {6}, {7} new and {8} already known"
                            + " movements, {9} issues, {10} ms",
                    number, total, sha8, imported.parserId(), imported.account().institution().code(),
                    imported.account().kind(), imported.period(), imported.newMovements(),
                    imported.matchedMovements(), imported.issues().size(), millis);
            case Unsupported unsupported -> log.log(System.Logger.Level.WARNING,
                    "File {0}/{1} ({2}) skipped, unsupported: {3}, {4} ms", number, total, sha8,
                    unsupported.reason(), millis);
            case Failed failed -> log.log(System.Logger.Level.DEBUG,
                    "File {0}/{1} ({2}) failed: {3}, {4} ms", number, total, sha8, failed.code(), millis);
            case AlreadyImported ignored -> log.log(System.Logger.Level.DEBUG,
                    "File {0}/{1} ({2}) already imported, {3} ms", number, total, sha8, millis);
            default -> log.log(System.Logger.Level.DEBUG, "File {0}/{1} ({2}): {3}, {4} ms", number, total, sha8,
                    result.getClass().getSimpleName(), millis);
        }
    }

    private void logSummary(List<FileImportResult> results, long millis) {
        long imported = results.stream().filter(Imported.class::isInstance).count();
        long already = results.stream().filter(AlreadyImported.class::isInstance).count();
        long failed = results.stream().filter(Failed.class::isInstance).count();
        long unsupported = results.stream().filter(Unsupported.class::isInstance).count();
        int newMovements = results.stream().filter(Imported.class::isInstance).map(Imported.class::cast)
                .mapToInt(Imported::newMovements).sum();
        log.log(System.Logger.Level.INFO,
                "Import finished in {0} ms: {1} files, {2} imported ({3} new movements), {4} already imported,"
                        + " {5} failed, {6} unsupported",
                millis, results.size(), imported, newMovements, already, failed, unsupported);
    }

    /**
     * Runs once per batch, after every statement is stored (a transfer has two sides that may come from different
     * files). It is idempotent and best effort: its failure never changes the import result.
     */
    private void detectTransfers() {
        try {
            transferDetection.detectInternalTransfers();
        } catch (RuntimeException e) {
            log.log(System.Logger.Level.ERROR, "Transfer detection failed after import", e);
        }
    }

    /**
     * Runs once per batch after the transfer detection (the rules look at the stored movements). Idempotent and best
     * effort like the detection: its failure never changes the import result.
     */
    private void classify() {
        try {
            classification.applyClassificationRules();
        } catch (RuntimeException e) {
            log.log(System.Logger.Level.ERROR, "Classification failed after import", e);
        }
    }

    /** A faulty listener must never stop the batch. */
    private static void notifyListener(Runnable call) {
        try {
            call.run();
        } catch (RuntimeException _) {
            // progress is best effort
        }
    }

    private FileImportResult importFile(SourceFile file, boolean readAgain) {
        Optional<String> sha = file.sha256();
        if (file.kind() != SourceFileKind.PDF) {
            sha.ifPresent(hash -> reject(hash, DocumentStatus.UNSUPPORTED, NOT_A_PDF_CODE, Map.of()));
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

        ExtractedDocument extracted;
        try {
            extracted = ProtectedPdfOpener.extract(extractor, passwords, file.path());
        } catch (PdfExtractionException e) {
            return failed(STAGE_EXTRACT, NO_PARSER, sha, e.code(), FailureParams.sanitize(e.params()));
        } catch (RuntimeException e) {
            return failed(STAGE_EXTRACT, NO_PARSER, sha, UNEXPECTED_ERROR, unexpected(e));
        }
        if (sha.isPresent() && !sha.get().equals(extracted.sha256())) {
            return failed(STAGE_EXTRACT, NO_PARSER, sha, SHA_MISMATCH, Map.of());
        }
        String hash = extracted.sha256();
        Optional<String> knownSha = Optional.of(hash);

        StatementParser parser;
        try {
            parser = registry.select(extracted);
        } catch (UnsupportedStatementException _) {
            reject(hash, DocumentStatus.UNSUPPORTED, NO_PARSER_CODE, Map.of());
            return new Unsupported(knownSha, UnsupportedReason.NO_PARSER);
        } catch (DomainException e) {
            return failed(STAGE_SELECT_PARSER, NO_PARSER, knownSha, e.code(), FailureParams.sanitize(e.params()));
        } catch (RuntimeException e) {
            return failed(STAGE_SELECT_PARSER, NO_PARSER, knownSha, UNEXPECTED_ERROR, unexpected(e));
        }

        List<Statement> parsed;
        try {
            parsed = parser.parse(extracted);
        } catch (DomainException e) {
            return failed(STAGE_PARSE, parser.id(), knownSha, e.code(), FailureParams.sanitize(e.params()));
        } catch (RuntimeException e) {
            return failed(STAGE_PARSE, parser.id(), knownSha, UNEXPECTED_ERROR, unexpected(e));
        }
        if (parsed.isEmpty()) {
            return failed(STAGE_PARSE, parser.id(), knownSha, UNEXPECTED_ERROR, Map.of("exception", "EmptyParseResult"));
        }

        if (outdated.isPresent()) {
            return replace(outdated.get(), parser, parsed);
        }
        return store(hash, parser, parsed);
    }

    private boolean hasNewData(KnownDocument known) {
        return known.parserId().map(id -> registry.revision(id) > known.parserRevision()).orElse(false);
    }

    /**
     * Nothing changes unless the new reading reconciles, comes from the same parser and holds exactly the stored
     * movements: what the user classified must stay where it is.
     */
    private FileImportResult replace(KnownDocument known, StatementParser parser, List<Statement> statements) {
        String sha256 = known.sha256();
        if (!known.parserId().equals(Optional.of(parser.id()))
                || statements.stream().anyMatch(s -> s.reconciliation() == ReconciliationStatus.NOT_RECONCILED)) {
            return failed(STAGE_RECONCILE, parser.id(), Optional.of(sha256), NOT_RECONCILED, Map.of());
        }
        List<ImportedStatement> reading = new ArrayList<>();
        List<List<UUID>> movements = new ArrayList<>();
        for (int ordinal = 0; ordinal < statements.size(); ordinal++) {
            Statement statement = statements.get(ordinal);
            List<MovementKey> keys = MovementKeys.of(statement.transactions());
            UUID accountId = statement.account().id();
            movements.add(keys.stream().map(key -> FactIds.movement(accountId, key.value())).toList());
            reading.add(new ImportedStatement(ordinal, statement, keys));
        }
        if (!movements.equals(documents.findMovementIds(known.documentId()))) {
            return failed(STAGE_RECONCILE, parser.id(), Optional.of(sha256), MOVEMENTS_DIFFER, Map.of());
        }
        documents.replaceReading(new DocumentImport(known.documentId(), sha256, parser.id(), reading, List.of(),
                clock.now(), parser.revision()));
        return new ReadAgain(sha256, parser.id());
    }

    /**
     * All or nothing per document: if one statement (one currency section) does not reconcile, the whole document
     * fails and nothing is stored. The overlap with the stored statements is checked per ledger, that is per account
     * and currency, and the statements are stored together in one transaction.
     */
    private FileImportResult store(String sha256, StatementParser parser, List<Statement> statements) {
        String parserId = parser.id();
        if (statements.stream().anyMatch(s -> s.reconciliation() == ReconciliationStatus.NOT_RECONCILED)) {
            List<Statement> broken = statements.stream()
                    .filter(statement -> statement.reconciliation() == ReconciliationStatus.NOT_RECONCILED).toList();
            log.log(System.Logger.Level.WARNING, "File {0}: {1} of {2} statements do not reconcile ({3})",
                    sha8(sha256), broken.size(), statements.size(),
                    broken.stream().map(statement -> statement.getClass().getSimpleName()).distinct().toList());
            return failed(STAGE_RECONCILE, parserId, Optional.of(sha256), NOT_RECONCILED, Map.of());
        }
        List<ImportedStatement> imported = new ArrayList<>();
        List<DocumentIssue> issues = new ArrayList<>();
        for (int ordinal = 0; ordinal < statements.size(); ordinal++) {
            Statement statement = statements.get(ordinal);
            List<MovementKey> keys = MovementKeys.of(statement.transactions());
            UUID accountId = statement.account().id();
            List<OverlappingStatement> overlapping =
                    documents.findOverlapping(accountId, statement.currency(), statement.period());
            issues.addAll(OverlapCheck.check(statement.period(), keys, overlapping));
            imported.add(new ImportedStatement(ordinal, statement, keys));
        }

        ImportCounts counts = documents.saveImported(
                new DocumentImport(FactIds.document(sha256), sha256, parserId, imported, issues, clock.now(),
                        parser.revision()));
        Statement first = statements.getFirst();
        return new Imported(sha256, parserId, first.account(), first.period(),
                counts.newMovements(), counts.matchedMovements(), issues);
    }

    /**
     * Only the exception class is kept: its message could contain text of the document (personal data). A bug in
     * one file must not stop the rest of the batch; failures of the store itself are not caught here and do abort.
     */
    private Map<String, String> unexpected(RuntimeException e) {
        String frames = java.util.Arrays.stream(e.getStackTrace()).limit(LOGGED_STACK_FRAMES)
                .map(StackTraceElement::toString).collect(java.util.stream.Collectors.joining(" <- "));
        log.log(System.Logger.Level.ERROR, "Unexpected {0} while importing a file, at {1}",
                e.getClass().getSimpleName(), frames);
        return Map.of("exception", e.getClass().getSimpleName());
    }

    private FileImportResult failed(String stage, String parserId, Optional<String> sha256, String code,
            Map<String, String> params) {
        log.log(System.Logger.Level.WARNING, "File {0} failed at {1} (parser {2}): {3} {4}",
                sha256.map(ImportStatementsUseCase::sha8).orElse("none"), stage, parserId, code, loggable(params));
        sha256.ifPresent(hash -> reject(hash, DocumentStatus.FAILED, code, params));
        return new Failed(sha256, code, params);
    }

    /** Only the parameters that are safe to log (see LOGGABLE_PARAMS), in a stable order. */
    private static Map<String, String> loggable(Map<String, String> params) {
        Map<String, String> safe = new java.util.TreeMap<>();
        params.forEach((key, value) -> {
            if (LOGGABLE_PARAMS.contains(key)) {
                safe.put(key, value);
            }
        });
        return safe;
    }

    private static String sha8(String sha256) {
        return sha256.substring(0, Math.min(8, sha256.length()));
    }

    private void reject(String sha256, DocumentStatus status, String code, Map<String, String> params) {
        documents.saveRejected(new DocumentRejection(sha256, status, code, params, clock.now()));
    }
}
