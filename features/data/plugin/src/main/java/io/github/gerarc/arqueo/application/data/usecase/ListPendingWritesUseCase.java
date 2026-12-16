package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.application.data.utils.PendingWrites;
import io.github.gerarc.arqueo.domain.data.api.ListPendingWritesServicePort;
import io.github.gerarc.arqueo.domain.data.model.PendingWrite;

import java.util.List;

/** Lists the batches that wait for the user's confirmation. */
public final class ListPendingWritesUseCase implements ListPendingWritesServicePort {

    private final PendingWrites pending;

    public ListPendingWritesUseCase(PendingWrites pending) {
        this.pending = pending;
    }

    @Override
    public List<PendingWrite> listPendingWrites() {
        return pending.all();
    }
}
