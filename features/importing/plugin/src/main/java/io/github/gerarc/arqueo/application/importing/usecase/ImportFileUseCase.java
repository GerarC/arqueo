package io.github.gerarc.arqueo.application.importing.usecase;

import io.github.gerarc.arqueo.domain.importing.spi.StatementImporterSource;
import io.github.gerarc.arqueo.application.importing.service.FailureRecorder;
import io.github.gerarc.arqueo.application.importing.service.StatementStorage;
import io.github.gerarc.arqueo.domain.classification.api.ApplyClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.importing.api.ImportFileServicePort;
import io.github.gerarc.arqueo.domain.importing.model.AlreadyImported;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.model.Failed;
import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;
import io.github.gerarc.arqueo.domain.importing.model.Imported;
import io.github.gerarc.arqueo.domain.importing.model.StatementImportedEvent;
import io.github.gerarc.arqueo.domain.importing.model.StatementRejectedEvent;
import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentCommandPort;
import io.github.gerarc.arqueo.domain.importing.spi.StatementImporter;
import io.github.gerarc.arqueo.domain.importing.utils.FailureParams;
import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.transfer.api.DetectInternalTransfersServicePort;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static io.github.gerarc.arqueo.application.importing.utils.constants.ImportFileConstants.IMPORTER_REVISION;
import static io.github.gerarc.arqueo.application.importing.utils.constants.ImportFileConstants.NOT_RECONCILED;
import static io.github.gerarc.arqueo.application.importing.utils.constants.ImportFileConstants.UNEXPECTED_ERROR;
import static io.github.gerarc.arqueo.application.importing.utils.constants.ImportFileConstants.UNKNOWN_IMPORTER;

/**
 * Imports a file that is not a PDF with an importer a plugin contributed. It stores exactly like a PDF import: the file
 * hash makes it idempotent, a statement that does not reconcile fails the whole file and nothing is stored, and the
 * overlap with the stored statements is checked per ledger.
 */
public final class ImportFileUseCase implements ImportFileServicePort {

    private final StatementImporterSource importers;
    private final DocumentCommandPort documents;
    private final StatementStorage storage;
    private final FailureRecorder failures;
    private final DetectInternalTransfersServicePort transferDetection;
    private final ApplyClassificationRulesServicePort classification;
    private final EventPublisherPort events;

    public ImportFileUseCase(StatementImporterSource importers, DocumentCommandPort documents,
            StatementStorage storage, FailureRecorder failures, DetectInternalTransfersServicePort transferDetection,
            ApplyClassificationRulesServicePort classification, EventPublisherPort events) {
        this.events = Objects.requireNonNull(events, "events");
        this.importers = Objects.requireNonNull(importers, "importers");
        this.documents = Objects.requireNonNull(documents, "documents");
        this.storage = Objects.requireNonNull(storage, "storage");
        this.failures = Objects.requireNonNull(failures, "failures");
        this.transferDetection = Objects.requireNonNull(transferDetection, "transferDetection");
        this.classification = Objects.requireNonNull(classification, "classification");
    }

    @Override
    public FileImportResult importFile(String importerId, byte[] content) {
        Objects.requireNonNull(content, "content");
        String sha256 = sha256(content);

        StatementImporter importer = findImporter(importerId).orElse(null);
        if (importer == null) {
            return new Failed(Optional.of(sha256), UNKNOWN_IMPORTER, Map.of());
        }
        if (isAlreadyImported(sha256)) {
            return new AlreadyImported(sha256);
        }

        List<Statement> statements;
        try {
            statements = importer.read(content, sha256);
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

        Imported imported = storage.save(sha256, importer.id(), IMPORTER_REVISION, statements);
        afterImport(imported);
        return imported;
    }

    private Optional<StatementImporter> findImporter(String importerId) {
        return importers.importers().stream()
                .filter(candidate -> candidate.id().equals(importerId))
                .findFirst();
    }

    private boolean isAlreadyImported(String sha256) {
        return documents.findBySha256(sha256)
                .filter(doc -> doc.status() == DocumentStatus.IMPORTED)
                .isPresent();
    }

    private void afterImport(Imported imported) {
        bestEffort(() -> events.publish(new StatementImportedEvent(
                imported.account().institution().code(),
                imported.period().from(),
                imported.period().to(),
                imported.newMovements())));
        bestEffort(transferDetection::detectInternalTransfers);
        bestEffort(classification::applyClassificationRules);
    }

    private FileImportResult rejected(String sha256, String code, Map<String, String> params) {
        failures.reject(sha256, DocumentStatus.FAILED, code, params);
        bestEffort(() -> events.publish(new StatementRejectedEvent(code)));
        return new Failed(Optional.of(sha256), code, params);
    }

    private static void bestEffort(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException _) {
            // Best-effort side effects never change the import result.
        }
    }

    private static String sha256(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
