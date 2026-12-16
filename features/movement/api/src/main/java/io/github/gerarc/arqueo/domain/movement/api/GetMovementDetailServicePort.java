package io.github.gerarc.arqueo.domain.movement.api;

import io.github.gerarc.arqueo.domain.movement.model.MovementDetail;
import io.github.gerarc.arqueo.domain.movement.model.MovementDetailQuery;

import java.util.Optional;

/** Tells everything known about one movement and where it comes from. */
public interface GetMovementDetailServicePort {

    /** The detail of the movement; empty when it is not stored (any more). */
    Optional<MovementDetail> getMovementDetail(MovementDetailQuery query);
}
