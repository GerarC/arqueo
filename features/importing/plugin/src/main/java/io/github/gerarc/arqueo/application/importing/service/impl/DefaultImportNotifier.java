package io.github.gerarc.arqueo.application.importing.service.impl;

import io.github.gerarc.arqueo.application.importing.service.ImportNotifier;
import io.github.gerarc.arqueo.domain.classification.api.ApplyClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.importing.model.Failed;
import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;
import io.github.gerarc.arqueo.domain.importing.model.ImportEnded;
import io.github.gerarc.arqueo.domain.importing.model.ImportProgressListener;
import io.github.gerarc.arqueo.domain.importing.model.ImportReport;
import io.github.gerarc.arqueo.domain.importing.model.Imported;
import io.github.gerarc.arqueo.domain.importing.model.StatementImportedEvent;
import io.github.gerarc.arqueo.domain.importing.model.StatementRejectedEvent;
import io.github.gerarc.arqueo.domain.importing.model.Unsupported;
import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;
import io.github.gerarc.arqueo.domain.transfer.api.DetectInternalTransfersServicePort;

import java.nio.file.Path;

import static io.github.gerarc.arqueo.application.importing.utils.constants.ImportStatementsUseCaseConstants.NO_PARSER_CODE;

public final class DefaultImportNotifier implements ImportNotifier {

    private final System.Logger log = System.getLogger(DefaultImportNotifier.class.getName());

    private final DetectInternalTransfersServicePort transferDetection;
    private final ApplyClassificationRulesServicePort classification;
    private final EventPublisherPort events;

    public DefaultImportNotifier(DetectInternalTransfersServicePort transferDetection,
            ApplyClassificationRulesServicePort classification, EventPublisherPort events) {
        this.transferDetection = transferDetection;
        this.classification = classification;
        this.events = events;
    }

    @Override
    public void started(ImportProgressListener listener, int files) {
        notifyListener(() -> listener.started(files));
    }

    @Override
    public void announce(FileImportResult result) {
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

    @Override
    public void fileFinished(ImportProgressListener listener, int number, Path path, FileImportResult result) {
        notifyListener(() -> listener.fileFinished(number, path, result));
    }

    /**
     * A transfer has two sides that may come from different files, so this waits for the whole batch. Both steps are
     * idempotent and best effort: their failure never changes the import result.
     */
    @Override
    public void statementsStored() {
        try {
            transferDetection.detectInternalTransfers();
        } catch (RuntimeException e) {
            log.log(System.Logger.Level.ERROR, "Transfer detection failed after import", e);
        }
        try {
            classification.applyClassificationRules();
        } catch (RuntimeException e) {
            log.log(System.Logger.Level.ERROR, "Classification failed after import", e);
        }
    }

    @Override
    public void ended(ImportReport report) {
        try {
            events.publish(new ImportEnded(report));
        } catch (RuntimeException e) {
            log.log(System.Logger.Level.WARNING, "An import listener failed", e);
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
}
