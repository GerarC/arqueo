package io.github.gerarc.arqueo.pluginapi.domain.widget.model;

import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;

/**
 * One key figure: the first row of the query, the field {@code valueField} of it.
 *
 * @param query      the question (usually grouped and aggregated)
 * @param valueField the field or aggregate alias to show
 * @param label      the text above the figure
 * @param format     how to show the value
 */
public record KpiSpec(DataQuery query, String valueField, String label, ValueFormat format) implements WidgetSpec {
}
