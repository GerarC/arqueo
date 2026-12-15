package io.github.gerarc.arqueo.pluginapi.domain.widget.model;

import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;

import java.util.function.Function;

import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.KIND_WIDGET;

/**
 * A widget together with the way to run queries as the plugin that contributed it ({@code data} is that plugin's own
 * data port), so the host runs the widget's query with that plugin's scopes and nothing more. The host creates it;
 * plugins contribute {@link WidgetContribution}.
 */
public record BoundWidget(WidgetContribution widget, Function<DataQuery, DataRows> data) implements Contribution {

    @Override
    public String kind() {
        return KIND_WIDGET;
    }

    @Override
    public String id() {
        return widget.id();
    }
}
