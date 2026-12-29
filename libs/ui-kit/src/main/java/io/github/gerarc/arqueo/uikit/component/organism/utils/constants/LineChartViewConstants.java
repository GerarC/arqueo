package io.github.gerarc.arqueo.uikit.component.organism.utils.constants;

import io.github.gerarc.arqueo.uikit.component.organism.LineChartView;

/** Constants of {@link LineChartView}. */
public final class LineChartViewConstants {

    private LineChartViewConstants() {
    }

    public static final double TOOLTIP_OFFSET = 14;

    /** Radius of the dot that marks the point the tooltip talks about. */
    public static final double DOT_RADIUS = 5;

    /** With more lines than this the tooltip names only the line nearest to the pointer. */
    public static final int MAX_ROWS_IN_TOOLTIP = 3;

    /** With more lines than this the legend moves from above the chart to a scrolling column beside it. */
    /** Most points one line draws; a longer line keeps evenly spaced ones. */
    public static final int MAX_POINTS = 600;

    public static final int MANY_SERIES = 4;

    public static final double LEGEND_SIDE_WIDTH = 240;
    /** Under this width the legend goes under the plot. */
    public static final double NARROW_WIDTH = 520;
}
