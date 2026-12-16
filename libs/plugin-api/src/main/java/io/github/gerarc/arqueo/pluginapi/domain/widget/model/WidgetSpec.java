package io.github.gerarc.arqueo.pluginapi.domain.widget.model;

/**
 * What a widget shows, described as data: the host draws it with the application's own components and runs its query
 * with the scopes of the plugin, so the plugin runs no UI code.
 */
public sealed interface WidgetSpec permits KpiSpec, TableSpec, ChartSpec, CalendarSpec {
}
