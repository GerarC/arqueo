package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.application.data.utils.BatchChangeCodec;
import io.github.gerarc.arqueo.application.data.utils.EntityChangeApplier;
import io.github.gerarc.arqueo.application.data.utils.EntityWriter;
import io.github.gerarc.arqueo.application.data.utils.WriteGuard;
import io.github.gerarc.arqueo.domain.data.api.SaveEntitiesServicePort;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.ChangeOperation;
import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.domain.data.model.DeleteEntityCommand;
import io.github.gerarc.arqueo.domain.data.model.EntityChangedEvent;
import io.github.gerarc.arqueo.domain.data.model.SaveEntitiesCommand;
import io.github.gerarc.arqueo.domain.data.model.SaveEntityCommand;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogCommandPort;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogQueryPort;
import io.github.gerarc.arqueo.domain.data.spi.DatabaseBackupPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.MAX_BATCH_SIZE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.BAD_VALUE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.CONFLICT;

/**
 * Applies a batch of changes together. The changes are applied in order; if one fails, the ones already applied are
 * put back and nothing stays. The batch is one entry of the change log (so one undo reverts all of it) and the events
 * are published only once the whole batch is in.
 */
public final class SaveEntitiesUseCase implements SaveEntitiesServicePort {

    private final EntityChangeApplier applier;
    private final WriteGuard guard;
    private final ChangeLogCommandPort log;
    private final ClockPort clock;
    private final EventPublisherPort events;

    public SaveEntitiesUseCase(List<EntityWriter> writers, ChangeLogCommandPort log, ClockPort clock,
            EventPublisherPort events, ChangeLogQueryPort history, DatabaseBackupPort backups) {
        this.applier = new EntityChangeApplier(writers, clock);
        this.guard = new WriteGuard(history, backups, clock);
        this.log = log;
        this.clock = clock;
        this.events = events;
    }

    @Override
    public List<String> saveEntities(SaveEntitiesCommand command) {
        if (command.size() == 0) {
            return List.of();
        }
        if (command.size() > MAX_BATCH_SIZE) {
            throw new DataQueryException(BAD_VALUE, "batch");
        }
        guard.check(command.actor(), command.size());
        List<ChangeRecord> done = new ArrayList<>();
        Set<String> touched = new HashSet<>();
        try {
            for (SaveEntityCommand save : command.saves()) {
                if (save.id().isPresent() && !touched.add(save.entity() + "/" + save.id().get())) {
                    throw new DataQueryException(CONFLICT, save.entity(), save.id().get());
                }
                done.add(applier.save(save));
            }
            for (DeleteEntityCommand delete : command.deletes()) {
                if (!touched.add(delete.entity() + "/" + delete.id())) {
                    throw new DataQueryException(CONFLICT, delete.entity(), delete.id());
                }
                done.add(applier.delete(delete));
            }
        } catch (RuntimeException failure) {
            for (int i = done.size() - 1; i >= 0; i--) {
                applier.revert(done.get(i));
            }
            throw failure;
        }
        log.record(BatchChangeCodec.encode(UUID.randomUUID(), clock.now(), command.actor(), done));
        done.forEach(change -> events.publish(new EntityChangedEvent(change.entity(), change.entityId(),
                change.operation(), change.actor())));
        return done.stream().filter(change -> change.operation() != ChangeOperation.DELETE)
                .map(ChangeRecord::entityId).toList();
    }
}
