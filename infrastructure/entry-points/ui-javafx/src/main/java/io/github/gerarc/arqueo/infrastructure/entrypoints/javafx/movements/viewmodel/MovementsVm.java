package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel;

import java.util.List;

/** The result of a movements query: the rows, whether more matched than were returned, and the year it is for. */
public record MovementsVm(int year, List<MovementRowVm> rows, boolean truncated, String rowCountText) {

    public MovementsVm {
        rows = List.copyOf(rows);
    }
}
