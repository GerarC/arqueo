package io.github.gerarc.arqueo.uikit.component.organism.model;

import io.github.gerarc.arqueo.uikit.theme.Tone;

import java.util.List;

/**
 * A named line. A {@link Tone} gives it a meaningful colour (income green, expense red), the same one the bar charts
 * use for it; without one the line takes the next colour of the chart palette.
 */
public record LineChartViewSeries(String name, List<Point> points, Tone tone) {

    public LineChartViewSeries {
        points = List.copyOf(points);
    }

    public LineChartViewSeries(String name, List<Point> points) {
        this(name, points, null);
    }
}
