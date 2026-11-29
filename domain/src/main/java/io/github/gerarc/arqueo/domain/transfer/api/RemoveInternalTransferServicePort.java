package io.github.gerarc.arqueo.domain.transfer.api;

import java.util.UUID;

/** Lets the user discard a detected transfer. */
public interface RemoveInternalTransferServicePort {

    /**
     * Marks the match as removed; the pair is never created again.
     *
     * @throws io.github.gerarc.arqueo.domain.transfer.exception.TransferMatchNotFoundException if there is no
     *         active match with this id
     */
    void removeInternalTransfer(UUID matchId);
}
