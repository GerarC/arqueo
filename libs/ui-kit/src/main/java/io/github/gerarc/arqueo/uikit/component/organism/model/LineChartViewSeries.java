package io.github.gerarc.arqueo.uikit.component.organism.model;

import java.util.List;

/** A named line. */
public record LineChartViewSeries(String name, List<Point> points) {

    public LineChartViewSeries {
        points = List.copyOf(points);
    }
}
