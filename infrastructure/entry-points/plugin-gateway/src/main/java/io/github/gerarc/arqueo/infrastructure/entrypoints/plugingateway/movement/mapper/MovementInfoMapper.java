package io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.movement.mapper;

import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.pluginapi.domain.movement.model.MovementInfo;

/** Turns a movement of the domain into what a plugin sees. */
public final class MovementInfoMapper {

    private MovementInfoMapper() {
    }

    public static MovementInfo toContract(MovementView movement) {
        return new MovementInfo(movement.date(), movement.amount().amount(),
                movement.amount().currency().getCurrencyCode(), movement.description(), movement.internalTransfer());
    }
}
