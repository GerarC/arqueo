package io.github.gerarc.arqueo.domain.plugin.api;

import io.github.gerarc.arqueo.domain.plugin.model.PluginInfo;

import java.util.List;

/** Looks at the plugins folder again without restarting, and lists what is there now. */
public interface RescanPluginsServicePort {

    List<PluginInfo> rescanPlugins();
}
