package io.github.gerarc.arqueo.domain.shared.model;

import java.util.Objects;

/**
 * Who a plugin is. What it needs is not written here: the kernel reads it from the plugin's declarations.
 *
 * @param id      unique, stable identifier (lower-case words joined by dashes)
 * @param version the plugin's own version
 * @param name    human readable name
 * @param trust   how far the kernel trusts it
 */
public record PluginDescriptor(String id, String version, String name, TrustLevel trust) {

    public PluginDescriptor {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        Objects.requireNonNull(version, "version");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(trust, "trust");
    }

    /** A system plugin. */
    public static PluginDescriptor system(String id, String version, String name) {
        return new PluginDescriptor(id, version, name, TrustLevel.SYSTEM);
    }
}
