package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model;

import io.github.gerarc.arqueo.domain.plugin.model.PluginInfo;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * What looking at one plugin JAR produced.
 *
 * @param running present only while the plugin's code runs (it was approved and loaded)
 */
public record LoadedPlugin(PluginInfo info, List<Contribution> contributions, Optional<RunningPlugin> running) {

    public LoadedPlugin {
        Objects.requireNonNull(info, "info");
        contributions = List.copyOf(contributions);
        Objects.requireNonNull(running, "running");
    }

    /** A plugin whose code does not run (not approved, or it could not be used). */
    public LoadedPlugin(PluginInfo info) {
        this(info, List.of(), Optional.empty());
    }
}
