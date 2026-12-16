package io.github.gerarc.arqueo.pluginapi.domain.widget.model;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;

import java.util.Objects;

import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.KIND_WIDGET;

/**
 * Adds a widget described by a spec: a key figure, a table, a chart or a calendar over a query. The plugin needs the
 * {@code data:} scopes of the entities the query reads; without them it fails to load. Works on every frontend.
 *
 * @param id    identifier, unique among widgets
 * @param title what the widget is called
 * @param size  how much room it asks for
 * @param spec  what it shows
 */
public record WidgetContribution(String id, String title, WidgetSize size, WidgetSpec spec) implements Contribution {

    public WidgetContribution {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(size, "size");
        Objects.requireNonNull(spec, "spec");
    }

    @Override
    public String kind() {
        return KIND_WIDGET;
    }
}
