package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.pluginschema.adapter;

import io.github.gerarc.arqueo.domain.shared.model.SchemaMigration;
import io.github.gerarc.arqueo.domain.shared.spi.PluginDatabase;
import io.github.gerarc.arqueo.domain.shared.spi.PluginSchemaPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.exception.SqliteAdapterException;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.pluginschema.utils.PluginSchemaMigrator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.pluginschema.utils.constants.PluginSchemaConstants.PLUGIN_ID;

/** One SQLite file per plugin, next to the application database. Plugins that need no tables get no file. */
public final class PluginSchemaAdapter implements PluginSchemaPort {

    private final SqliteDatabase application;
    private final Path folder;
    private final Path backups;

    public PluginSchemaAdapter(SqliteDatabase application, Path folder, Path backups) {
        this.application = Objects.requireNonNull(application, "application");
        this.folder = Objects.requireNonNull(folder, "folder");
        this.backups = Objects.requireNonNull(backups, "backups");
    }

    @Override
    public PluginDatabase open(String pluginId, List<SchemaMigration> migrations, boolean readsApplicationData) {
        SqliteDatabase database = SqliteDatabase.openUnmigrated(fileOf(pluginId));
        PluginSchemaMigrator.migrate(database, migrations);
        return new SqlitePluginDatabase(database, readsApplicationData ? application.file() : null);
    }

    @Override
    public void drop(String pluginId) {
        Path file = fileOf(pluginId);
        if (!Files.exists(file)) {
            return;
        }
        try {
            // Fold the write-ahead log into the file so the copy is complete.
            try (Connection connection = SqliteDatabase.openUnmigrated(file).connect();
                 Statement statement = connection.createStatement()) {
                statement.execute("PRAGMA wal_checkpoint(TRUNCATE)");
            } catch (SQLException e) {
                throw Jdbc.failure(e);
            }
            Files.createDirectories(backups);
            Files.copy(file, backups.resolve(pluginId + "-" + Instant.now().toEpochMilli() + ".db"));
            Files.delete(file);
            Files.deleteIfExists(Path.of(file + "-wal"));
            Files.deleteIfExists(Path.of(file + "-shm"));
        } catch (IOException e) {
            throw new SqliteAdapterException("Cannot delete the private database of a plugin", e);
        }
    }

    private Path fileOf(String pluginId) {
        if (pluginId == null || !PLUGIN_ID.matcher(pluginId).matches()) {
            throw new IllegalArgumentException("Plugin id is not a safe name");
        }
        return folder.resolve(pluginId + ".db");
    }
}
