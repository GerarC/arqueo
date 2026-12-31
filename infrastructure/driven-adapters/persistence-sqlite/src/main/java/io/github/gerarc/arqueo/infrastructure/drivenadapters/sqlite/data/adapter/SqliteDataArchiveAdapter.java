package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.adapter;

import io.github.gerarc.arqueo.domain.data.exception.BackupException;
import io.github.gerarc.arqueo.domain.data.spi.DataArchivePort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.migration.Migrations;
import org.sqlite.SQLiteConfig;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Objects;
import java.util.Optional;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.utils.constants.DataArchiveConstants.LAST_BACKUP_SUFFIX;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.utils.constants.DataArchiveConstants.RESTORE_SUFFIX;

/** Backups are consistent copies of the database ({@code VACUUM INTO}), safe to take while the application runs. */
public final class SqliteDataArchiveAdapter implements DataArchivePort {

    private final SqliteDatabase database;

    public SqliteDataArchiveAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public void write(Path target) {
        Path file = target.toAbsolutePath();
        if (file.equals(database.file())) {
            throw new BackupException("backup.failed");
        }
        try {
            // Written aside first: an existing backup is only replaced by a complete one.
            Path partial = file.resolveSibling(file.getFileName() + ".partial");
            Files.deleteIfExists(partial);
            database.jdbi().useHandle(handle ->
                    handle.execute("VACUUM INTO '" + partial.toString().replace("'", "''") + "'"));
            Files.move(partial, file, StandardCopyOption.REPLACE_EXISTING);
            Files.writeString(beside(LAST_BACKUP_SUFFIX), Instant.now().toString(), StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException e) {
            throw new BackupException("backup.failed", e);
        }
    }

    @Override
    public void stageRestore(Path source) {
        check(source);
        try {
            Files.copy(source, beside(RESTORE_SUFFIX), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BackupException("backup.failed", e);
        }
    }

    @Override
    public Optional<Instant> lastWritten() {
        try {
            Path marker = beside(LAST_BACKUP_SUFFIX);
            return Files.exists(marker)
                    ? Optional.of(Instant.parse(Files.readString(marker, StandardCharsets.UTF_8).strip()))
                    : Optional.empty();
        } catch (IOException | DateTimeParseException _) {
            return Optional.empty();
        }
    }

    /** The file must be a sound database of this application, no newer than it. */
    private static void check(Path source) {
        SQLiteConfig readOnly = new SQLiteConfig();
        readOnly.setReadOnly(true);
        try (Connection connection = readOnly.createConnection("jdbc:sqlite:" + source.toAbsolutePath());
                Statement statement = connection.createStatement()) {
            try (ResultSet result = statement.executeQuery("PRAGMA integrity_check")) {
                if (!result.next() || !"ok".equals(result.getString(1))) {
                    throw new BackupException("backup.notArqueo");
                }
            }
            try (ResultSet result = statement.executeQuery("SELECT max(version) FROM schema_version")) {
                int version = result.next() ? result.getInt(1) : 0;
                if (version == 0) {
                    throw new BackupException("backup.notArqueo");
                }
                if (version > Migrations.all().getLast().version()) {
                    throw new BackupException("backup.newer");
                }
            }
        } catch (SQLException e) {
            throw new BackupException("backup.notArqueo", e);
        }
    }

    private Path beside(String suffix) {
        return database.file().resolveSibling(database.file().getFileName() + suffix);
    }
}
