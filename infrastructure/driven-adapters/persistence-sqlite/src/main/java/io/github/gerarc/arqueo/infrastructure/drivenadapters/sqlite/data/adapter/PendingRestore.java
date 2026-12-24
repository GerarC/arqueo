package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.adapter;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.utils.constants.DataArchiveConstants.BEFORE_RESTORE_PREFIX;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.utils.constants.DataArchiveConstants.RESTORE_SUFFIX;

/** Puts a staged backup in place before the database is opened, keeping a copy of what it replaces. */
public final class PendingRestore {

    private PendingRestore() {
    }

    public static void apply(Path databaseFile, Path backups) {
        Path file = databaseFile.toAbsolutePath();
        Path staged = file.resolveSibling(file.getFileName() + RESTORE_SUFFIX);
        if (!Files.exists(staged)) {
            return;
        }
        try {
            if (Files.exists(file)) {
                Files.createDirectories(backups);
                Path kept = backups.resolve(BEFORE_RESTORE_PREFIX + Instant.now().toString().replace(':', '-'));
                Files.copy(file, kept.resolveSibling(kept.getFileName() + ".db"));
                Path log = file.resolveSibling(file.getFileName() + "-wal");
                if (Files.exists(log)) {
                    Files.copy(log, kept.resolveSibling(kept.getFileName() + ".db-wal"));
                }
                // The old journal must not be replayed on top of the restored file.
                Files.deleteIfExists(log);
                Files.deleteIfExists(file.resolveSibling(file.getFileName() + "-shm"));
            }
            Files.move(staged, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
