package io.github.gerarc.arqueo.pluginapi.domain.event.model;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresPermission;

/**
 * The application started or is about to close.
 *
 * @param closing {@code false} when it started, {@code true} when it is about to close
 */
@RequiresPermission(PluginPermission.READ_LIFECYCLE)
public record AppLifecycle(boolean closing) implements ArqueoEvent {
}
