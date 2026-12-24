package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.application.data.service.impl.DefaultBatchApplier;
import io.github.gerarc.arqueo.application.data.service.impl.DefaultBatchGate;
import io.github.gerarc.arqueo.application.data.service.impl.DefaultBatchRecorder;
import io.github.gerarc.arqueo.application.data.utils.PendingWrites;
import io.github.gerarc.arqueo.application.data.utils.WriteGuard;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogCommandPort;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogQueryPort;
import io.github.gerarc.arqueo.domain.data.spi.DatabaseBackupPort;
import io.github.gerarc.arqueo.domain.data.spi.EntityWriter;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;

import java.util.List;
import java.util.function.IntSupplier;

/** Builds the batch use case with the real services, as the plugin does. */
final class DataUseCases {

    private DataUseCases() {
    }

    /** With no threshold: every batch is applied at once. */
    static SaveEntitiesUseCase saveEntities(List<EntityWriter> writers, ChangeLogCommandPort log, ClockPort clock,
            EventPublisherPort events, ChangeLogQueryPort history, DatabaseBackupPort backups) {
        return saveEntities(writers, log, clock, events, history, backups, () -> Integer.MAX_VALUE,
                new PendingWrites());
    }

    static SaveEntitiesUseCase saveEntities(List<EntityWriter> writers, ChangeLogCommandPort log, ClockPort clock,
            EventPublisherPort events, ChangeLogQueryPort history, DatabaseBackupPort backups,
            IntSupplier bulkThreshold, PendingWrites pending) {
        return new SaveEntitiesUseCase(new DefaultBatchGate(bulkThreshold, pending, clock),
                new WriteGuard(history, backups, clock), new DefaultBatchApplier(writers, clock),
                new DefaultBatchRecorder(log, clock, events));
    }
}
