package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.migration;

import java.util.Objects;

/** One versioned schema script stored as a classpath resource. */
public record Migration(int version, String description, String resource) {

    public Migration {
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(resource, "resource");
        if (version < 1) {
            throw new IllegalArgumentException("version is 1-based");
        }
    }
}
