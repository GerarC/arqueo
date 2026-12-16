package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.model;

import java.util.Set;

/**
 * The plugins one plugin names in its manifest.
 *
 * @param required ids that must be running for it to load
 * @param optional ids it may call when they run
 */
public record Dependencies(Set<String> required, Set<String> optional) {

    public Dependencies {
        required = Set.copyOf(required);
        optional = Set.copyOf(optional);
    }

    public static final Dependencies NONE = new Dependencies(Set.of(), Set.of());

    public boolean mentions(String id) {
        return required.contains(id) || optional.contains(id);
    }
}
