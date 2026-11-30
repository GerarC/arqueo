package io.github.gerarc.arqueo.application.importing.usecase;

import static io.github.gerarc.arqueo.application.importing.utils.constants.ImportStatementsUseCaseConstants.NOT_A_PDF_CODE;
import static io.github.gerarc.arqueo.application.importing.utils.constants.ImportStatementsUseCaseConstants.NOT_RECONCILED;
import static io.github.gerarc.arqueo.application.importing.utils.constants.ImportStatementsUseCaseConstants.NO_PARSER_CODE;
import static io.github.gerarc.arqueo.application.importing.utils.constants.ImportStatementsUseCaseConstants.SHA_MISMATCH;
import static io.github.gerarc.arqueo.application.importing.utils.constants.ImportStatementsUseCaseConstants.UNEXPECTED_ERROR;

import io.github.gerarc.arqueo.application.importing.utils.OverlapCheck;
import io.github.gerarc.arqueo.application.statement.utils.StatementParserRegistry;
import io.github.gerarc.arqueo.domain.classification.api.ApplyClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.model.ApplyResult;
import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfTextExtractor;
import io.github.gerarc.arqueo.domain.importing.api.ImportStatementsServicePort;
import io.github.gerarc.arqueo.domain.importing.model.AlreadyImported;
import io.github.gerarc.arqueo.domain.importing.model.DocumentImport;
import io.github.gerarc.arqueo.domain.importing.model.DocumentIssue;
import io.github.gerarc.arqueo.domain.importing.model.DocumentRejection;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.model.Failed;
import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;
import io.github.gerarc.arqueo.domain.importing.model.ImportCounts;
import io.github.gerarc.arqueo.domain.importing.model.ImportProgressListener;
import io.github.gerarc.arqueo.domain.importing.model.ImportReport;
import io.github.gerarc.arqueo.domain.importing.model.ImportRequest;
import io.github.gerarc.arqueo.domain.importing.model.Imported;
import io.github.gerarc.arqueo.domain.importing.model.ImportedStatement;
import io.github.gerarc.arqueo.domain.importing.model.KnownDocument;
import io.github.gerarc.arqueo.domain.importing.model.OverlappingStatement;
import io.github.gerarc.arqueo.domain.importing.model.SourceFile;
import io.github.gerarc.arqueo.domain.importing.model.SourceFileKind;
import io.github.gerarc.arqueo.domain.importing.model.Unsupported;
import io.github.gerarc.arqueo.domain.importing.model.UnsupportedReason;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentCommandPort;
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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Imports statement PDFs one file at a time and idempotently by file hash (ADR 0018).
 *
 * <p>It never touches the file system (the {@link DocumentFileSource} does) and never prints or logs
 * anything: what happened to each file travels in the report as codes and parameters.
 */
public final class ImportStatementsUseCase implements ImportStatementsServicePort {

    private final DocumentFileSource files;
    private final PdfTextExtractor extractor;
    private final PdfPasswordProvider passwords;
    private final StatementParserRegistry registry;
    private final DocumentCommandPort documents;
    private final ClockPort clock;
    private final DetectInternalTransfersServicePort transferDetection;
    private final ApplyClassificationRulesServicePort classification;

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
        this.files = files;
        this.extractor = extractor;
        this.passwords = passwords;
        this.registry = registry;
        this.documents = documents;
        this.clock = clock;
        this.transferDetection = transferDetection;
        this.classification = classification;
    }

    @Override
    public ImportReport importStatements(ImportRequest request) {
        Set<String> seen = new HashSet<>();
        List<FileImportResult> results = new ArrayList<>();
        List<SourceFile> listed = files.list(request.sources());
        ImportProgressListener listener = request.listener();
        notifyListener(() -> listener.started(listed.size()));
        int position = 0;
        for (SourceFile file : listed) {
            position++;
            FileImportResult result;
            if (file.sha256().isPresent() && !seen.add(file.sha256().get())) {
                result = new AlreadyImported(file.sha256().get());
            } else {
                result = importFile(file);
            }
            results.add(result);
            int number = position;
            notifyListener(() -> listener.fileFinished(number, file.path(), result));
        }
        if (results.stream().anyMatch(Imported.class::isInstance)) {
            detectTransfers();
            classify();
        }
        return new ImportReport(results);
    }

    /**
     * Runs once per batch, after every statement is stored (a transfer has two sides that may come from different
     * files). It is idempotent and best effort: its failure never changes the import result.
     */
    private void detectTransfers() {
        try {
            transferDetection.detectInternalTransfers();
        } catch (RuntimeException _) {
            // detection is best effort
        }
    }

    /**
     * Runs once per batch after the transfer detection (the rules look at the stored movements). Idempotent and best
     * effort like the detection: its failure never changes the import result.
     */
    private void classify() {
        try {
            classification.applyClassificationRules();
        } catch (RuntimeException _) {
            // classification is best effort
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

    private FileImportResult importFile(SourceFile file) {
        Optional<String> sha = file.sha256();
        if (file.kind() != SourceFileKind.PDF) {
            sha.ifPresent(hash -> reject(hash, DocumentStatus.UNSUPPORTED, NOT_A_PDF_CODE, Map.of()));
            return new Unsupported(sha, UnsupportedReason.NOT_A_PDF);
        }
        if (sha.isPresent()) {
            Optional<KnownDocument> known = documents.findBySha256(sha.get());
            if (known.isPresent() && known.get().status() == DocumentStatus.IMPORTED) {
                return new AlreadyImported(sha.get());
            }
        }

        ExtractedDocument extracted;
        try {
            extracted = extractor.extract(file.path(), passwords);
        } catch (PdfExtractionException e) {
            return failed(sha, e.code(), FailureParams.sanitize(e.params()));
        } catch (RuntimeException e) {
            return failed(sha, UNEXPECTED_ERROR, unexpected(e));
        }
        if (sha.isPresent() && !sha.get().equals(extracted.sha256())) {
            return failed(sha, SHA_MISMATCH, Map.of());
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
            return failed(knownSha, e.code(), FailureParams.sanitize(e.params()));
        } catch (RuntimeException e) {
            return failed(knownSha, UNEXPECTED_ERROR, unexpected(e));
        }

        List<Statement> parsed;
        try {
            parsed = parser.parse(extracted);
        } catch (DomainException e) {
            return failed(knownSha, e.code(), FailureParams.sanitize(e.params()));
        } catch (RuntimeException e) {
            return failed(knownSha, UNEXPECTED_ERROR, unexpected(e));
        }
        if (parsed.isEmpty()) {
            return failed(knownSha, UNEXPECTED_ERROR, Map.of("exception", "EmptyParseResult"));
        }

        return store(hash, parser.id(), parsed);
    }

    /**
     * All or nothing per document: if one statement (one currency section) does not reconcile, the whole document
     * fails and nothing is stored. The overlap with the stored statements is checked per ledger, that is per account
     * and currency, and the statements are stored together in one transaction.
     */
    private FileImportResult store(String sha256, String parserId, List<Statement> statements) {
        if (statements.stream().anyMatch(s -> s.reconciliation() == ReconciliationStatus.NOT_RECONCILED)) {
            return failed(Optional.of(sha256), NOT_RECONCILED, Map.of());
        }
        List<ImportedStatement> imported = new ArrayList<>();
        List<DocumentIssue> issues = new ArrayList<>();
        for (int ordinal = 0; ordinal < statements.size(); ordinal++) {
            Statement statement = statements.get(ordinal);
            List<MovementKey> keys = MovementKeys.of(statement.transactions());
            UUID accountId = FactIds.account(statement.account());
            List<OverlappingStatement> overlapping =
                    documents.findOverlapping(accountId, statement.currency(), statement.period());
            issues.addAll(OverlapCheck.check(statement.period(), keys, overlapping));
            imported.add(new ImportedStatement(ordinal, statement, keys));
        }

        ImportCounts counts = documents.saveImported(
                new DocumentImport(FactIds.document(sha256), sha256, parserId, imported, issues, clock.now()));
        Statement first = statements.getFirst();
        return new Imported(sha256, parserId, first.account(), first.period(),
                counts.newMovements(), counts.matchedMovements(), issues);
    }

    /**
     * Only the exception class is kept: its message could contain text of the document (personal data). A bug in
     * one file must not stop the rest of the batch; failures of the store itself are not caught here and do abort.
     */
    private static Map<String, String> unexpected(RuntimeException e) {
        return Map.of("exception", e.getClass().getSimpleName());
    }

    private FileImportResult failed(Optional<String> sha256, String code, Map<String, String> params) {
        sha256.ifPresent(hash -> reject(hash, DocumentStatus.FAILED, code, params));
        return new Failed(sha256, code, params);
    }

    private void reject(String sha256, DocumentStatus status, String code, Map<String, String> params) {
        documents.saveRejected(new DocumentRejection(sha256, status, code, params, clock.now()));
    }
}
