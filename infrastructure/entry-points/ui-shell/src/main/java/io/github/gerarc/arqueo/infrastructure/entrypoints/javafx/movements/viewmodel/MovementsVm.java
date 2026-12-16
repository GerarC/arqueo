package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel;

import java.util.List;

/**
 * The result of a movements query: the rows, whether more matched than were returned, the year it is for and what
 * the kept movements add up to, one line per currency.
 */
public record MovementsVm(int year, List<MovementRowVm> rows, boolean truncated, String rowCountText,
        List<String> totalLines) {

    public MovementsVm {
        rows = List.copyOf(rows);
        totalLines = List.copyOf(totalLines);
    }

    /** A result without totals. */
    public MovementsVm(int year, List<MovementRowVm> rows, boolean truncated, String rowCountText) {
        this(year, rows, truncated, rowCountText, List.of());
    }
}
