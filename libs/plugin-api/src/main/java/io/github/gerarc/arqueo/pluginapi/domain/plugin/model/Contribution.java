package io.github.gerarc.arqueo.pluginapi.domain.plugin.model;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Platform;
import java.util.Set;

/**
 * Something a plugin adds to the application. Each kind of extension is a contribution type; the application
 * handles the kinds it knows and reports the others.
 */
public interface Contribution {

    /** The kind of extension, for example {@code parser}. */
    String kind();

    /** Identifier, unique among the contributions of the same kind. */
    String id();

    /** The frontends it can run on; every frontend by default. */
    default Set<Platform> platforms() {
        return Set.of(Platform.DESKTOP, Platform.WEB);
    }
}
