package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.application.data.utils.EntityChangeApplier;
import io.github.gerarc.arqueo.application.data.utils.EntityWriter;
import io.github.gerarc.arqueo.application.data.utils.WriteGuard;
import io.github.gerarc.arqueo.domain.data.api.DeleteEntityServicePort;
import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.domain.data.model.DeleteEntityCommand;
import io.github.gerarc.arqueo.domain.data.model.EntityChangedEvent;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogCommandPort;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogQueryPort;
import io.github.gerarc.arqueo.domain.data.spi.DatabaseBackupPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;

import java.util.List;

/** Deletes one row through the writer of its entity and logs it (with the fields it had) so it can be undone. */
public final class DeleteEntityUseCase implements DeleteEntityServicePort {

    private final EntityChangeApplier applier;
    private final WriteGuard guard;
    private final ChangeLogCommandPort log;
    private final EventPublisherPort events;

    public DeleteEntityUseCase(List<EntityWriter> writers, ChangeLogCommandPort log, ClockPort clock,
            EventPublisherPort events, ChangeLogQueryPort history, DatabaseBackupPort backups) {
        this.applier = new EntityChangeApplier(writers, clock);
        this.guard = new WriteGuard(history, backups, clock);
        this.log = log;
        this.events = events;
    }

    @Override
    public void deleteEntity(DeleteEntityCommand command) {
        guard.check(command.actor(), 1);
        ChangeRecord change = applier.delete(command);
        log.record(change);
        events.publish(new EntityChangedEvent(change.entity(), change.entityId(), change.operation(),
                change.actor()));
    }
}
