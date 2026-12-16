package io.github.gerarc.arqueo.kernelapi.plugin.model;

import java.util.List;
import java.util.Objects;

/**
 * Who a plugin is and what it needs. A plugin may ask the gateway only for services of the plugins it names in
 * {@code requires} or {@code optional}.
 *
 * @param id       unique, stable identifier (lower-case words joined by dashes)
 * @param version  the plugin's own version
 * @param name     human readable name
 * @param trust    how far the kernel trusts it
 * @param requires plugins that must be running for this one to start; it starts after them and stops before them
 * @param optional plugins used when present; they start first when they are there
 */
public record PluginDescriptor(String id, String version, String name, TrustLevel trust, List<String> requires,
                               List<String> optional) {

    public PluginDescriptor {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        Objects.requireNonNull(version, "version");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(trust, "trust");
        requires = List.copyOf(requires == null ? List.of() : requires);
        optional = List.copyOf(optional == null ? List.of() : optional);
    }

    /** A system plugin with no dependencies. */
    public static PluginDescriptor system(String id, String version, String name) {
        return new PluginDescriptor(id, version, name, TrustLevel.SYSTEM, List.of(), List.of());
    }

    /** The same plugin requiring other plugins. */
    public PluginDescriptor requiring(String... pluginIds) {
        return new PluginDescriptor(id, version, name, trust, List.of(pluginIds), optional);
    }

    /** The same plugin using other plugins when they are there. */
    public PluginDescriptor using(String... pluginIds) {
        return new PluginDescriptor(id, version, name, trust, requires, List.of(pluginIds));
    }
}
