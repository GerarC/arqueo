package io.github.gerarc.arqueo.pluginapi.domain.event.model;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresPermission;

/**
 * The user opened a view: a built-in one ({@code accounts}, {@code summary}, ...) or the id of a plugin's view. Only the
 * id, never what the view shows. Subscribing needs {@link PluginPermission#READ_LIFECYCLE}.
 *
 * @param viewId the view
 */
@RequiresPermission(PluginPermission.READ_LIFECYCLE)
public record ViewOpened(String viewId) implements ArqueoEvent {
}
