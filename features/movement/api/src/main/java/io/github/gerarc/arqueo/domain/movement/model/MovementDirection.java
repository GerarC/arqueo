package io.github.gerarc.arqueo.domain.movement.model;

/** Which movements a query keeps, by the sign of the amount. */
public enum MovementDirection {
    /** Every movement, zero amounts included. */
    ALL,
    /** Movements with a positive amount. */
    INFLOWS,
    /** Movements with a negative amount. */
    OUTFLOWS
}
