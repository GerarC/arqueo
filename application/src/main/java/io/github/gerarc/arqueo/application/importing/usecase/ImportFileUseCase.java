package io.github.gerarc.arqueo.application.importing.usecase;

import io.github.gerarc.arqueo.application.importing.utils.OverlapCheck;
import io.github.gerarc.arqueo.domain.classification.api.ApplyClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.importing.api.ImportFileServicePort;
import io.github.gerarc.arqueo.domain.importing.model.AlreadyImported;
import io.github.gerarc.arqueo.domain.importing.model.DocumentImport;
import io.github.gerarc.arqueo.domain.importing.model.DocumentIssue;
import io.github.gerarc.arqueo.domain.importing.model.DocumentRejection;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.model.Failed;
import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;
import io.github.gerarc.arqueo.domain.importing.model.ImportCounts;
import io.github.gerarc.arqueo.domain.importing.model.Imported;
import io.github.gerarc.arqueo.domain.importing.model.ImportedStatement;
import io.github.gerarc.arqueo.domain.importing.model.KnownDocument;
import io.github.gerarc.arqueo.domain.importing.model.OverlappingStatement;
import io.github.gerarc.arqueo.domain.importing.model.StatementImportedEvent;
import io.github.gerarc.arqueo.domain.importing.model.StatementRejectedEvent;
import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentCommandPort;
import io.github.gerarc.arqueo.domain.importing.spi.StatementImporter;
import io.github.gerarc.arqueo.domain.importing.utils.FailureParams;
import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.MovementKey;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.utils.MovementKeys;
import io.github.gerarc.arqueo.domain.transfer.api.DetectInternalTransfersServicePort;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import static io.github.gerarc.arqueo.application.importing.utils.constants.ImportFileConstants.NOT_RECONCILED;
import static io.github.gerarc.arqueo.application.importing.utils.constants.ImportFileConstants.UNEXPECTED_ERROR;
import static io.github.gerarc.arqueo.application.importing.utils.constants.ImportFileConstants.UNKNOWN_IMPORTER;

/**
 * Imports a file that is not a PDF with an importer a plugin contributed. It stores exactly like a PDF import: the file
 * hash makes it idempotent, a statement that does not reconcile fails the whole file and nothing is stored, and the
 * overlap with the stored statements is checked per ledger.
 */
public final class ImportFileUseCase implements ImportFileServicePort {

    private final Supplier<List<StatementImporter>> importers;
    private final DocumentCommandPort documents;
    private final ClockPort clock;
    private final DetectInternalTransfersServicePort transferDetection;
    private final ApplyClassificationRulesServicePort classification;
    private final EventPublisherPort events;

    public ImportFileUseCase(Supplier<List<StatementImporter>> importers, DocumentCommandPort documents,
            ClockPort clock, DetectInternalTransfersServicePort transferDetection,
            ApplyClassificationRulesServicePort classification) {
        this(importers, documents, clock, transferDetection, classification, EventPublisherPort.none());
    }

    public ImportFileUseCase(Supplier<List<StatementImporter>> importers, DocumentCommandPort documents,
            ClockPort clock, DetectInternalTransfersServicePort transferDetection,
            ApplyClassificationRulesServicePort classification, EventPublisherPort events) {
        this.events = Objects.requireNonNull(events, "events");
        this.importers = Objects.requireNonNull(importers, "importers");
        this.documents = Objects.requireNonNull(documents, "documents");
        this.clock = Objects.requireNonNull(clock, "clock");
        this.transferDetection = Objects.requireNonNull(transferDetection, "transferDetection");
        this.classification = Objects.requireNonNull(classification, "classification");
    }

    @Override
    public FileImportResult importFile(String importerId, byte[] content) {
        String sha256 = sha256(content);
        Optional<StatementImporter> importer = importers.get().stream()
                .filter(candidate -> candidate.id().equals(importerId)).findFirst();
        if (importer.isEmpty()) {
            return new Failed(Optional.of(sha256), UNKNOWN_IMPORTER, Map.of());
        }
        Optional<KnownDocument> known = documents.findBySha256(sha256);
        if (known.isPresent() && known.get().status() == DocumentStatus.IMPORTED) {
            return new AlreadyImported(sha256);
        }
        List<Statement> statements;
        try {
            statements = importer.get().read(content, sha256);
        } catch (DomainException e) {
            return rejected(sha256, e.code(), FailureParams.sanitize(e.params()));
        } catch (RuntimeException _) {
            // Only the code is kept: the message of a plugin could carry text of the file.
            return rejected(sha256, UNEXPECTED_ERROR, Map.of());
        }
        if (statements.isEmpty()) {
            return rejected(sha256, UNEXPECTED_ERROR, Map.of());
        }
        if (statements.stream().anyMatch(s -> s.reconciliation() == ReconciliationStatus.NOT_RECONCILED)) {
            return rejected(sha256, NOT_RECONCILED, Map.of());
        }
        FileImportResult result = store(sha256, importer.get().id(), statements);
        if (result instanceof Imported imported) {
            try {
                events.publish(new StatementImportedEvent(imported.account().institution().code(),
                        imported.period().from(), imported.period().to(), imported.newMovements()));
            } catch (RuntimeException _) {
                // listeners never change the result
            }
            try {
                transferDetection.detectInternalTransfers();
                classification.applyClassificationRules();
            } catch (RuntimeException _) {
                // Best effort, like after a PDF import: it never changes the result.
            }
        }
        return result;
    }

    private FileImportResult store(String sha256, String importerId, List<Statement> statements) {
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
                new DocumentImport(FactIds.document(sha256), sha256, importerId, imported, issues, clock.now()));
        Statement first = statements.getFirst();
        return new Imported(sha256, importerId, first.account(), first.period(), counts.newMovements(),
                counts.matchedMovements(), issues);
    }

    private FileImportResult rejected(String sha256, String code, Map<String, String> params) {
        try {
            events.publish(new StatementRejectedEvent(code));
        } catch (RuntimeException _) {
            // listeners never change the result
        }
        documents.saveRejected(new DocumentRejection(sha256, DocumentStatus.FAILED, code, params, clock.now()));
        return new Failed(Optional.of(sha256), code, params);
    }

    private static String sha256(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
