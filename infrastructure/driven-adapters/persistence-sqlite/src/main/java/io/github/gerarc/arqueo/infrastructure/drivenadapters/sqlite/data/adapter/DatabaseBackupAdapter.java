package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.adapter;

import io.github.gerarc.arqueo.domain.data.spi.DatabaseBackupPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Copies the database with {@code VACUUM INTO} (a consistent snapshot, even while the application runs) into a backups
 * folder next to it, and keeps the latest five copies.
 */
public final class DatabaseBackupAdapter implements DatabaseBackupPort {

    private static final int KEEP = 5;
    private static final String PREFIX = "arqueo-";
    private static final String SUFFIX = ".db";

    private final SqliteDatabase database;
    private final Path folder;

    public DatabaseBackupAdapter(SqliteDatabase database, Path folder) {
        this.database = Objects.requireNonNull(database, "database");
        this.folder = Objects.requireNonNull(folder, "folder");
    }

    @Override
    public void backup() {
        try {
            Files.createDirectories(folder);
            Path target = folder.resolve(PREFIX + Instant.now().toString().replace(':', '-') + SUFFIX);
            try (Connection connection = database.connect()) {
                // The path is ours, never the user's: a quote in it would only break the statement.
                Jdbc.execute(connection, "VACUUM INTO '" + target.toAbsolutePath().toString().replace("'", "''") + "'");
            }
            prune();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    private void prune() throws IOException {
        List<Path> backups;
        try (Stream<Path> files = Files.list(folder)) {
            backups = files.filter(file -> file.getFileName().toString().startsWith(PREFIX)
                    && file.getFileName().toString().endsWith(SUFFIX)).sorted().toList();
        }
        for (Path old : backups.subList(0, Math.max(0, backups.size() - KEEP))) {
            Files.deleteIfExists(old);
        }
    }
}
