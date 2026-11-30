package io.github.gerarc.arqueo.uikit.component.organism.model;

import java.util.List;

/** A named series (one bar in every group). */
public record BarChartViewSeries(String name, List<Bar> bars) {

    public BarChartViewSeries {
        bars = List.copyOf(bars);
    }
}
