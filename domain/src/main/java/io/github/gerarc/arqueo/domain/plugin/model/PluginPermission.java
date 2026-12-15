package io.github.gerarc.arqueo.domain.plugin.model;

import java.util.Optional;

/**
 * What a plugin declares it needs from the application. It is a declaration the user reads before approving; the
 * application only hands the plugin the ports that match what it declared.
 */
public enum PluginPermission {
    READ_MOVEMENTS,
    READ_ACCOUNTS,
    READ_REPORTS;

    public static Optional<PluginPermission> parse(String text) {
        for (PluginPermission permission : values()) {
            if (permission.name().equalsIgnoreCase(text.strip())) {
                return Optional.of(permission);
            }
        }
        return Optional.empty();
    }
}
