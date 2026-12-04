package io.github.gerarc.arqueo.domain.transfer.model;

import io.github.gerarc.arqueo.domain.movement.model.MovementView;

import java.util.Objects;
import java.util.UUID;

/** An active internal transfer with both of its sides as a movement list shows them. */
public record InternalTransferView(UUID matchId, MovementView outflow, MovementView inflow) {

    public InternalTransferView {
        Objects.requireNonNull(matchId, "matchId");
        Objects.requireNonNull(outflow, "outflow");
        Objects.requireNonNull(inflow, "inflow");
    }
}
