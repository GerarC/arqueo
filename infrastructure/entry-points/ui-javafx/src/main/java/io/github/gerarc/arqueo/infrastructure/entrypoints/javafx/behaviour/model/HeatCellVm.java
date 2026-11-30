package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.model;

import java.time.LocalDate;

/** One day of a calendar: its colour step (1 to 4) and the tooltip text. */
public record HeatCellVm(LocalDate date, int level, String tooltip) {
}
