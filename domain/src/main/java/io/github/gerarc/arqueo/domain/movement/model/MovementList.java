package io.github.gerarc.arqueo.domain.movement.model;

import java.util.List;

/**
 * The movements a query found.
 *
 * @param rows      the movements, by date
 * @param truncated whether more movements matched than the rows returned
 * @param totals    what every movement the filter kept adds up to, per currency (not only the rows returned)
 */
public record MovementList(List<MovementView> rows, boolean truncated, List<MovementTotals> totals) {

    public MovementList {
        rows = List.copyOf(rows);
        totals = List.copyOf(totals);
    }

    /** A list without totals. */
    public MovementList(List<MovementView> rows, boolean truncated) {
        this(rows, truncated, List.of());
    }
}
