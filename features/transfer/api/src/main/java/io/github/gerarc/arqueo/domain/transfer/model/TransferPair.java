package io.github.gerarc.arqueo.domain.transfer.model;

import java.util.Objects;
import java.util.UUID;

/** The two movements of a transfer, outflow first. */
public record TransferPair(UUID outflowMovementId, UUID inflowMovementId) {

    public TransferPair {
        Objects.requireNonNull(outflowMovementId, "outflowMovementId");
        Objects.requireNonNull(inflowMovementId, "inflowMovementId");
    }
}
