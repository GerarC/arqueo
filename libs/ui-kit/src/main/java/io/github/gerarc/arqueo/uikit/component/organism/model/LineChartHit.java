package io.github.gerarc.arqueo.uikit.component.organism.model;

import io.github.gerarc.arqueo.uikit.component.organism.LineChartView;

/**
 * The point of one line that the pointer is nearest to in a {@link LineChartView}.
 *
 * @param lineIndex the position of that line among all the lines of the chart
 * @param point     the point of the line on the day nearest to the pointer
 */
public record LineChartHit(int lineIndex, Point point) {
}
