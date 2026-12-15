package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model;

import io.github.gerarc.arqueo.domain.plugin.model.PluginInfo;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;

import java.util.List;

/** What looking at one plugin JAR produced. */
public record LoadedPlugin(PluginInfo info, List<Contribution> contributions) {

    public LoadedPlugin {
        contributions = List.copyOf(contributions);
    }
}
