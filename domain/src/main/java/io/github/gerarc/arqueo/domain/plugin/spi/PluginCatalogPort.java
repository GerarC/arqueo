package io.github.gerarc.arqueo.domain.plugin.spi;

import io.github.gerarc.arqueo.domain.plugin.model.PluginInfo;

import java.util.List;

/** The plugins found when the application started, with the approval each one has now. */
public interface PluginCatalogPort {

    List<PluginInfo> plugins();
}
