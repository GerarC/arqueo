package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.model;

import java.time.LocalDate;

/** One point: its day, the value to plot and the balance text for its tooltip. */
public record PointVm(LocalDate date, double plotted, String balanceText) {
}
