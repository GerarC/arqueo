package io.github.gerarc.arqueo.domain.plugin.api;

import io.github.gerarc.arqueo.domain.plugin.model.PluginInfo;

import java.util.List;

/** Lists the plugins found in the plugins folder, with the approval each one has now. */
public interface ListPluginsServicePort {

    List<PluginInfo> listPlugins();
}
