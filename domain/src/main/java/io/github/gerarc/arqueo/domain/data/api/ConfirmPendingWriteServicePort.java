package io.github.gerarc.arqueo.domain.data.api;

import java.util.UUID;

/** Applies a batch that waited for confirmation, or throws it away. */
public interface ConfirmPendingWriteServicePort {

    /**
     * @param accept {@code true} applies the batch as one change (and one undo), {@code false} discards it
     * @throws io.github.gerarc.arqueo.domain.data.exception.DataQueryException when there is no such pending batch
     *         ({@code data.notFound}) or when applying it fails
     */
    void answerPendingWrite(UUID id, boolean accept);
}
