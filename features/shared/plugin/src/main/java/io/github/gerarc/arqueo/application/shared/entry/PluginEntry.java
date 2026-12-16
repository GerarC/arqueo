package io.github.gerarc.arqueo.application.shared.entry;

import io.github.gerarc.arqueo.domain.shared.model.PluginStatus;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** A registered plugin and its current status. */
public final class PluginEntry {

    private final Plugin plugin;
    private PluginStatus status;
    private Throwable failure;

    public PluginEntry(Plugin plugin) {
        this.plugin = plugin;
        this.status = PluginStatus.stopped(plugin.descriptor().id());
    }

    public Plugin plugin() {
        return plugin;
    }

    public PluginStatus status() {
        return status;
    }

    public void status(PluginStatus status) {
        this.status = status;
    }

    /** Why the plugin failed to start, when the cause was an exception. */
    public Throwable failure() {
        return failure;
    }

    public void failure(Throwable failure) {
        this.failure = failure;
    }
}
