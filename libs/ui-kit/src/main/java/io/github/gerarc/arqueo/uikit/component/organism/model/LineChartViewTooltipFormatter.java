package io.github.gerarc.arqueo.uikit.component.organism.model;

import java.time.LocalDate;

/** Builds the tooltip text of a point. */
@FunctionalInterface
public interface LineChartViewTooltipFormatter {
    String format(String seriesName, LocalDate date, double value);
}
