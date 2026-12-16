package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.application.data.utils.PendingWrites;
import io.github.gerarc.arqueo.domain.data.api.ConfirmPendingWriteServicePort;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;

import java.util.UUID;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.NOT_FOUND;

/** Applies a held batch as one change when the user confirms it, or throws it away. */
public final class ConfirmPendingWriteUseCase implements ConfirmPendingWriteServicePort {

    private final PendingWrites pending;
    private final SaveEntitiesUseCase save;

    public ConfirmPendingWriteUseCase(PendingWrites pending, SaveEntitiesUseCase save) {
        this.pending = pending;
        this.save = save;
    }

    @Override
    public void answerPendingWrite(UUID id, boolean accept) {
        var held = pending.take(id).orElseThrow(() -> new DataQueryException(NOT_FOUND, "pendingWrite", id.toString()));
        if (accept) {
            save.applyConfirmed(held.command());
        }
    }
}
