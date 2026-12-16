package io.github.gerarc.arqueo.application.shared.kernel.plugin;

import io.github.gerarc.arqueo.domain.shared.model.PluginStatus;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** A registered plugin and its current status. */
final class PluginEntry {

    private final Plugin plugin;
    private PluginStatus status;
    private Throwable failure;

    PluginEntry(Plugin plugin) {
        this.plugin = plugin;
        this.status = PluginStatus.stopped(plugin.descriptor().id());
    }

    Plugin plugin() {
        return plugin;
    }

    PluginStatus status() {
        return status;
    }

    void status(PluginStatus status) {
        this.status = status;
    }

    /** Why the plugin failed to start, when the cause was an exception. */
    Throwable failure() {
        return failure;
    }

    void failure(Throwable failure) {
        this.failure = failure;
    }
}
