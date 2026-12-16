package io.github.gerarc.arqueo.pluginapi.domain.widget.model;

import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;

/**
 * A chart over the rows of a query: one point or bar per row, {@code xField} for the label and {@code yField} for the
 * value (numbers are only drawn, never added up in the chart).
 */
public record ChartSpec(ChartKind kind, DataQuery query, String xField, String yField) implements WidgetSpec {
}
