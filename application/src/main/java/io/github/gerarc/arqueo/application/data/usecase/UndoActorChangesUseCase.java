package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.application.data.utils.EntityChangeApplier;
import io.github.gerarc.arqueo.application.data.utils.EntityWriter;
import io.github.gerarc.arqueo.domain.data.api.UndoActorChangesServicePort;
import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.domain.data.model.UndoResult;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogCommandPort;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogQueryPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import java.util.ArrayList;
import java.util.List;

/**
 * Reverts the changes of one actor, newest first, through the same writers: updates are put back, creations deleted,
 * deletions created again and a batch is reverted as a whole. A change whose row was changed by anyone else since (its
 * current state is not what the change left), or that its entity cannot take back, is not touched and is listed as a
 * conflict.
 */
public final class UndoActorChangesUseCase implements UndoActorChangesServicePort {

    private final EntityChangeApplier applier;
    private final ChangeLogQueryPort queries;
    private final ChangeLogCommandPort commands;
    private final ClockPort clock;

    public UndoActorChangesUseCase(List<EntityWriter> writers, ChangeLogQueryPort queries,
            ChangeLogCommandPort commands, ClockPort clock) {
        this.applier = new EntityChangeApplier(writers, clock);
        this.queries = queries;
        this.commands = commands;
        this.clock = clock;
    }

    @Override
    public UndoResult undoChangesOf(String actor) {
        int undone = 0;
        List<String> conflicts = new ArrayList<>();
        for (ChangeRecord change : queries.findByActor(actor)) {
            if (change.undone()) {
                continue;
            }
            if (!applier.revert(change)) {
                conflicts.add(change.entity() + ":" + change.entityId());
                continue;
            }
            commands.markUndone(change.id(), clock.now());
            undone++;
        }
        return new UndoResult(undone, conflicts);
    }
}
