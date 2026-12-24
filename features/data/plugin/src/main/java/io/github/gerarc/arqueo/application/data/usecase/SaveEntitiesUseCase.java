package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.application.data.service.WriteGuard;
import io.github.gerarc.arqueo.application.data.service.BatchApplier;
import io.github.gerarc.arqueo.application.data.service.BatchGate;
import io.github.gerarc.arqueo.application.data.service.BatchRecorder;
import io.github.gerarc.arqueo.domain.data.api.SaveEntitiesServicePort;
import io.github.gerarc.arqueo.domain.data.model.ChangeOperation;
import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.domain.data.model.SaveEntitiesCommand;
import java.util.List;

/**
 * Applies a batch of changes together. The changes are applied in order; if one fails, the ones already applied are
 * put back and nothing stays. The batch is one entry of the change log (so one undo reverts all of it) and the events
 * are published only once the whole batch is in. A batch bigger than the threshold the user set is not applied: it is held
 * until the user confirms it, and the caller gets {@code data.needsConfirmation}.
 */
public final class SaveEntitiesUseCase implements SaveEntitiesServicePort {

    private final BatchGate gate;
    private final WriteGuard guard;
    private final BatchApplier applier;
    private final BatchRecorder recorder;

    public SaveEntitiesUseCase(BatchGate gate, WriteGuard guard, BatchApplier applier, BatchRecorder recorder) {
        this.gate = gate;
        this.guard = guard;
        this.applier = applier;
        this.recorder = recorder;
    }

    @Override
    public List<String> saveEntities(SaveEntitiesCommand command) {
        if (command.size() == 0) {
            return List.of();
        }
        gate.admit(command);
        return applyConfirmed(command);
    }

    /** Applies a batch the user allowed (or one under the threshold). */
    public List<String> applyConfirmed(SaveEntitiesCommand command) {
        guard.check(command.actor(), command.size());
        List<ChangeRecord> done = applier.apply(command);
        recorder.record(command.actor(), done);
        return done.stream().filter(change -> change.operation() != ChangeOperation.DELETE)
                .map(ChangeRecord::entityId).toList();
    }
}
