package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.model;

import java.util.List;

/** The calendar of one year. */
public record YearVm(int year, List<HeatCellVm> cells) {
}
