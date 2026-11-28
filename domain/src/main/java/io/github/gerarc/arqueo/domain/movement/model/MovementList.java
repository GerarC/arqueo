package io.github.gerarc.arqueo.domain.movement.model;

import java.util.List;

/**
 * The movements a query found.
 *
 * @param rows      the movements, by date
 * @param truncated whether more movements matched than the rows returned
 */
public record MovementList(List<MovementView> rows, boolean truncated) {

    public MovementList {
        rows = List.copyOf(rows);
    }
}
