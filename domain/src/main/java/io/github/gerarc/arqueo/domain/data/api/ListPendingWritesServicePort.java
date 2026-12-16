package io.github.gerarc.arqueo.domain.data.api;

import io.github.gerarc.arqueo.domain.data.model.PendingWrite;

import java.util.List;

/** Lists the batches of writes that wait for the user to confirm them, oldest first. */
public interface ListPendingWritesServicePort {

    List<PendingWrite> listPendingWrites();
}
