package io.github.gerarc.arqueo.pluginapi.domain.status.model;

import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;

import java.util.function.Function;

import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.KIND_STATUS;

/**
 * A status item with the data port of the plugin that contributed it, so its query runs with that plugin's scopes. The
 * host creates it; plugins contribute {@link StatusItemContribution}.
 */
public record BoundStatusItem(StatusItemContribution item, Function<DataQuery, DataRows> data)
        implements Contribution {

    @Override
    public String kind() {
        return KIND_STATUS;
    }

    @Override
    public String id() {
        return item.id();
    }
}
