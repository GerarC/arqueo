package io.github.gerarc.arqueo.uikit.component.organism.model;

import io.github.gerarc.arqueo.uikit.theme.Tone;

import java.util.List;

/**
 * A named series (one bar in every group). A {@link Tone} gives the series a meaningful colour (income green, expense
 * red); without one the series takes the next colour of the chart palette.
 */
public record BarChartViewSeries(String name, List<Bar> bars, Tone tone) {

    public BarChartViewSeries {
        bars = List.copyOf(bars);
    }

    public BarChartViewSeries(String name, List<Bar> bars) {
        this(name, bars, null);
    }
}
