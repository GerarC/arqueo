package io.github.gerarc.arqueo.application.shared.entry;

import io.github.gerarc.arqueo.application.shared.service.impl.DeclaringRegistry;
import java.util.List;
import io.github.gerarc.arqueo.domain.shared.model.PluginStatus;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** A registered plugin and its current status. */
public final class PluginEntry {

    private final Plugin plugin;
    private PluginStatus status;
    private Throwable failure;
    private DeclaringRegistry declared;
    private List<String> requires = List.of();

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

    /** What the plugin declared the last time it was asked, or null when declaring failed. */
    public DeclaringRegistry declared() {
        return declared;
    }

    public void declared(DeclaringRegistry declared) {
        this.declared = declared;
    }

    /** The plugins this one needs, as derived from its declarations. */
    public List<String> requires() {
        return requires;
    }

    public void requires(List<String> requires) {
        this.requires = List.copyOf(requires);
    }
}
