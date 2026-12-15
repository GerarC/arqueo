package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.application.data.utils.BatchChangeCodec;
import io.github.gerarc.arqueo.application.data.utils.EntityChangeApplier;
import io.github.gerarc.arqueo.application.data.utils.EntityWriter;
import io.github.gerarc.arqueo.application.data.utils.PendingWrites;
import io.github.gerarc.arqueo.application.data.utils.WriteGuard;
import io.github.gerarc.arqueo.domain.data.api.SaveEntitiesServicePort;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.ChangeOperation;
import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.domain.data.model.DeleteEntityCommand;
import io.github.gerarc.arqueo.domain.data.model.EntityChangedEvent;
import io.github.gerarc.arqueo.domain.data.model.PendingWrite;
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
import java.util.function.IntSupplier;

import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.MAX_BATCH_SIZE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.BAD_VALUE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.CONFLICT;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.NEEDS_CONFIRMATION;

/**
 * Applies a batch of changes together. The changes are applied in order; if one fails, the ones already applied are
 * put back and nothing stays. The batch is one entry of the change log (so one undo reverts all of it) and the events
 * are published only once the whole batch is in. A batch bigger than the threshold the user set is not applied: it is held
 * until the user confirms it, and the caller gets {@code data.needsConfirmation}.
 */
public final class SaveEntitiesUseCase implements SaveEntitiesServicePort {

    private final EntityChangeApplier applier;
    private final WriteGuard guard;
    private final ChangeLogCommandPort log;
    private final ClockPort clock;
    private final EventPublisherPort events;
    private final IntSupplier bulkThreshold;
    private final PendingWrites pending;

    /** A use case with no threshold: every batch is applied at once. */
    public SaveEntitiesUseCase(List<EntityWriter> writers, ChangeLogCommandPort log, ClockPort clock,
            EventPublisherPort events, ChangeLogQueryPort history, DatabaseBackupPort backups) {
        this(writers, log, clock, events, history, backups, () -> Integer.MAX_VALUE, new PendingWrites());
    }

    /**
     * @param bulkThreshold a batch with more changes than this is held until the user confirms it (read on every call,
     *                      so the user's setting applies at once)
     * @param pending       where the held batches wait
     */
    public SaveEntitiesUseCase(List<EntityWriter> writers, ChangeLogCommandPort log, ClockPort clock,
            EventPublisherPort events, ChangeLogQueryPort history, DatabaseBackupPort backups,
            IntSupplier bulkThreshold, PendingWrites pending) {
        this.bulkThreshold = bulkThreshold;
        this.pending = pending;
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
        if (command.size() > bulkThreshold.getAsInt()) {
            pending.hold(new PendingWrite(UUID.randomUUID(), clock.now(), command));
            throw new DataQueryException(NEEDS_CONFIRMATION, command.actor());
        }
        return applyConfirmed(command);
    }

    /** Applies a batch the user allowed (or one under the threshold). */
    public List<String> applyConfirmed(SaveEntitiesCommand command) {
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
