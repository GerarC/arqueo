package io.github.gerarc.arqueo.pluginapi.domain.plugin.spi;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;

/**
 * The entry point of a plugin JAR. The manifest names the implementing class (it needs a public constructor without
 * parameters); the application creates it and calls {@link #register} once. When the user turns the plugin off, or
 * its file goes away, the application calls {@link #unregister} once, stops using what it contributed and makes the
 * ports it handed out refuse every later call; the plugin is never registered again on the same instance.
 */
public interface ArqueoPlugin {

    void register(PluginContext context);

    /**
     * Releases what the plugin holds outside what it contributed (threads, open files, caches). The default does
     * nothing, which is right for a plugin that only contributes.
     */
    default void unregister() {
    }
}
