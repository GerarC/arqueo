package io.github.gerarc.arqueo.domain.movement.api;

import io.github.gerarc.arqueo.domain.movement.model.MovementList;
import io.github.gerarc.arqueo.domain.movement.model.MovementQuery;

/** Finds the movements that match a query. */
public interface QueryMovementsServicePort {

    MovementList queryMovements(MovementQuery query);
}
