package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** The running plugins that can be called by id, so a plugin can use a service another one offers. */
public final class PluginServices {

    private final Map<String, PluginRuntimeContext> running = new ConcurrentHashMap<>();

    void add(String pluginId, PluginRuntimeContext context) {
        running.put(pluginId, context);
    }

    void remove(String pluginId, PluginRuntimeContext context) {
        running.remove(pluginId, context);
    }

    Optional<PluginRuntimeContext> provider(String pluginId) {
        return Optional.ofNullable(running.get(pluginId));
    }

    public boolean isRunning(String pluginId) {
        return running.containsKey(pluginId);
    }
}
