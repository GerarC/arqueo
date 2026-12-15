package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission;

/**
 * A port of the application a plugin may receive.
 *
 * @param permission the permission a plugin must declare to get it
 * @param port       the port itself
 */
public record PortGrant(PluginPermission permission, Object port) {
}
