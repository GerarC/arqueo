package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.application.data.utils.EntityChangeApplier;
import io.github.gerarc.arqueo.application.data.utils.EntityWriter;
import io.github.gerarc.arqueo.application.data.utils.WriteGuard;
import io.github.gerarc.arqueo.domain.data.api.SaveEntityServicePort;
import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.domain.data.model.EntityChangedEvent;
import io.github.gerarc.arqueo.domain.data.model.SaveEntityCommand;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogCommandPort;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogQueryPort;
import io.github.gerarc.arqueo.domain.data.spi.DatabaseBackupPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;

import java.util.List;

/**
 * Creates or changes one row of an editable entity through its writer (so the rules of the use case apply) and logs
 * what changed, with the editable fields before and after, so the change can be listed and undone.
 */
public final class SaveEntityUseCase implements SaveEntityServicePort {

    private final EntityChangeApplier applier;
    private final WriteGuard guard;
    private final ChangeLogCommandPort log;
    private final EventPublisherPort events;

    public SaveEntityUseCase(List<EntityWriter> writers, ChangeLogCommandPort log, ClockPort clock,
            EventPublisherPort events, ChangeLogQueryPort history, DatabaseBackupPort backups) {
        this.applier = new EntityChangeApplier(writers, clock);
        this.guard = new WriteGuard(history, backups, clock);
        this.log = log;
        this.events = events;
    }

    @Override
    public String saveEntity(SaveEntityCommand command) {
        guard.check(command.actor(), 1);
        ChangeRecord change = applier.save(command);
        log.record(change);
        events.publish(new EntityChangedEvent(change.entity(), change.entityId(), change.operation(),
                change.actor()));
        return change.entityId();
    }
}
