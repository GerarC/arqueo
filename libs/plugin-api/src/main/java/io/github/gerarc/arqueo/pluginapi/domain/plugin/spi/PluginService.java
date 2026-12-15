package io.github.gerarc.arqueo.pluginapi.domain.plugin.spi;

import java.util.Map;

/**
 * A service one plugin offers to the plugins that declared it in {@code requires} or {@code optional}. It takes and
 * returns plain data (strings, numbers, booleans, lists and maps of them), never types of the plugin, because every
 * plugin has its own class loader and an isolated one has its own process.
 */
public interface PluginService {

    Map<String, Object> call(Map<String, Object> request);
}
