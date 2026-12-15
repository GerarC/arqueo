package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.PluginRuntimeContext;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;

import java.net.URLClassLoader;
import java.nio.file.Path;

/**
 * A plugin whose code is running: what is needed to stop it.
 *
 * @param plugin  the instance created from its entry class
 * @param loader  its own class loader, closed when it stops
 * @param context the context it registered with, whose ports are withdrawn when it stops
 * @param copy    the private, verified copy of the JAR it runs from, deleted when it stops
 */
public record RunningPlugin(ArqueoPlugin plugin, URLClassLoader loader, PluginRuntimeContext context,
        Path copy) {
}
