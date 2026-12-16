package io.github.gerarc.arqueo.domain.storage.model;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Where the application keeps its data: the database file and, next to it, the folders for backups and plugins. The host
 * program offers it to the plugins that store things.
 *
 * @param databaseFile the SQLite file; created with its parent folders when absent
 */
public record StorageLocation(Path databaseFile) {

    public StorageLocation {
        Objects.requireNonNull(databaseFile, "databaseFile");
    }

    /** The folder the application's files live in. */
    public Path folder() {
        return databaseFile.toAbsolutePath().getParent();
    }

    /** Where backups taken before risky writes go. */
    public Path backups() {
        return folder().resolve("backups");
    }
}
