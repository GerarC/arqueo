package io.github.gerarc.arqueo.uikit.component.organism.model;

/** Builds the tooltip text of a bar. */
@FunctionalInterface
public interface BarChartViewTooltipFormatter {
    String format(String seriesName, String category, double value);
}
