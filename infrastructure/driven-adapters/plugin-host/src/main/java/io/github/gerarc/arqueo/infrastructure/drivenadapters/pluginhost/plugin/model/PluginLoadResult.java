package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model;

import io.github.gerarc.arqueo.domain.plugin.model.PluginInfo;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;

import java.util.List;

/**
 * The result of looking at the plugins folder.
 *
 * @param contributions what the loaded plugins contribute, in plugin file order
 * @param plugins       every JAR found, with its status
 */
public record PluginLoadResult(List<Contribution> contributions, List<PluginInfo> plugins) {

    public PluginLoadResult {
        contributions = List.copyOf(contributions);
        plugins = List.copyOf(plugins);
    }

    public static PluginLoadResult empty() {
        return new PluginLoadResult(List.of(), List.of());
    }
}
