package io.github.gerarc.arqueo.pluginapi.domain.widget.model;

import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;

/** A heat map with one square per day: the rows of a query, the day in {@code dateField}, the intensity in {@code valueField}. */
public record CalendarSpec(DataQuery query, String dateField, String valueField) implements WidgetSpec {
}
