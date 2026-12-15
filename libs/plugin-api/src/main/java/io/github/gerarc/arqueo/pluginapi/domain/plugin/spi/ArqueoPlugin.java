package io.github.gerarc.arqueo.pluginapi.domain.plugin.spi;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;

/**
 * The entry point of a plugin JAR. The manifest names the implementing class (it needs a public constructor without
 * parameters); the application creates it and calls {@link #register} once.
 */
public interface ArqueoPlugin {

    void register(PluginContext context);
}
