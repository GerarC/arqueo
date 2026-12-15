package io.github.gerarc.arqueo.application.plugin.usecase;

import io.github.gerarc.arqueo.domain.plugin.api.RescanPluginsServicePort;
import io.github.gerarc.arqueo.domain.plugin.model.PluginInfo;
import io.github.gerarc.arqueo.domain.plugin.spi.PluginCatalogPort;
import io.github.gerarc.arqueo.domain.plugin.spi.PluginRuntimePort;

import java.util.List;
import java.util.Objects;

/** Looks at the plugins folder again and lists the plugins as they are now. */
public final class RescanPluginsUseCase implements RescanPluginsServicePort {

    private final PluginRuntimePort runtime;
    private final PluginCatalogPort catalog;

    public RescanPluginsUseCase(PluginRuntimePort runtime, PluginCatalogPort catalog) {
        this.runtime = Objects.requireNonNull(runtime, "runtime");
        this.catalog = Objects.requireNonNull(catalog, "catalog");
    }

    @Override
    public List<PluginInfo> rescanPlugins() {
        runtime.rescan();
        return catalog.plugins();
    }
}
