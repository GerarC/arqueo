package io.github.gerarc.arqueo.domain.storage.model;

import java.util.Objects;

/** One versioned script of the private schema of a plugin. Versions start at 1 and never change once released. */
public record SchemaMigration(int version, String description, String sql) {

    public SchemaMigration {
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(sql, "sql");
        if (version < 1) {
            throw new IllegalArgumentException("version is 1-based");
        }
    }
}
