package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model;

import java.util.Set;
import java.util.function.Function;

/**
 * A port whose answers depend on what the plugin may see: every plugin that declared a scope starting with the prefix
 * gets its own instance, built from the scopes it declared.
 *
 * @param scopePrefix what a declared scope starts with for the plugin to get the port
 * @param factory     builds the port for the scopes one plugin declared
 */
public record ScopedPortGrant(String scopePrefix, Function<Set<String>, Object> factory) {
}
