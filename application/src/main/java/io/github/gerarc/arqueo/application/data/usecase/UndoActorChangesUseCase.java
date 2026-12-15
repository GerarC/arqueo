package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.application.data.utils.EntityWriter;
import io.github.gerarc.arqueo.domain.data.api.UndoActorChangesServicePort;
import io.github.gerarc.arqueo.domain.data.model.ChangeOperation;
import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.domain.data.model.UndoResult;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogCommandPort;
import io.github.gerarc.arqueo.domain.data.spi.ChangeLogQueryPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Reverts the changes of one actor, newest first, through the same writers. A change whose row was changed by anyone
 * else since (its current state is not what the change left) is not touched and is listed as a conflict.
 */
public final class UndoActorChangesUseCase implements UndoActorChangesServicePort {

    private final List<EntityWriter> writers;
    private final ChangeLogQueryPort queries;
    private final ChangeLogCommandPort commands;
    private final ClockPort clock;

    public UndoActorChangesUseCase(List<EntityWriter> writers, ChangeLogQueryPort queries,
            ChangeLogCommandPort commands, ClockPort clock) {
        this.writers = List.copyOf(writers);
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
            Optional<EntityWriter> writer = writers.stream()
                    .filter(candidate -> candidate.entity().equals(change.entity())).findFirst();
            if (writer.isEmpty() || change.operation() != ChangeOperation.UPDATE
                    || !writer.get().exists(change.entityId())
                    || !writer.get().current(change.entityId()).equals(change.after())) {
                conflicts.add(change.entity() + ":" + change.entityId());
                continue;
            }
            writer.get().apply(change.entityId(), change.before());
            commands.markUndone(change.id(), clock.now());
            undone++;
        }
        return new UndoResult(undone, conflicts);
    }
}
