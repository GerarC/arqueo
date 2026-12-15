package io.github.gerarc.arqueo.application.plugin.usecase;

import io.github.gerarc.arqueo.domain.plugin.api.ListPluginsServicePort;
import io.github.gerarc.arqueo.domain.plugin.model.PluginInfo;
import io.github.gerarc.arqueo.domain.plugin.spi.PluginCatalogPort;

import java.util.List;
import java.util.Objects;

/** Lists the plugins found at start. */
public final class ListPluginsUseCase implements ListPluginsServicePort {

    private final PluginCatalogPort catalog;

    public ListPluginsUseCase(PluginCatalogPort catalog) {
        this.catalog = Objects.requireNonNull(catalog, "catalog");
    }

    @Override
    public List<PluginInfo> listPlugins() {
        return catalog.plugins();
    }
}
