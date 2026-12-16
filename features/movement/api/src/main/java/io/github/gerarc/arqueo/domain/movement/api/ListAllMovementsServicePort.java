package io.github.gerarc.arqueo.domain.movement.api;

import io.github.gerarc.arqueo.domain.movement.model.MovementList;
import io.github.gerarc.arqueo.domain.movement.model.MovementQuery;

/** Finds every movement a query keeps, with no cap on the rows (for an export). */
public interface ListAllMovementsServicePort {

    MovementList listAllMovements(MovementQuery query);
}
