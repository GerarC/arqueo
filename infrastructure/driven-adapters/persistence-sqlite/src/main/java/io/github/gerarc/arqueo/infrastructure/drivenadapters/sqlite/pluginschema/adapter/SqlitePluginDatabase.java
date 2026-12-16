package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.pluginschema.adapter;

import io.github.gerarc.arqueo.domain.storage.spi.PluginDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import org.jdbi.v3.core.Handle;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.pluginschema.utils.constants.PluginSchemaConstants.APPLICATION_SCHEMA;

/**
 * The private file of a plugin is the connection's main database, so unqualified names are always its own. The
 * application data, when requested, is attached read-only: a write to it fails inside SQLite itself.
 */
final class SqlitePluginDatabase implements PluginDatabase {

    private final SqliteDatabase database;
    private final String applicationUri;
    private final ThreadLocal<Handle> inTransaction = new ThreadLocal<>();

    SqlitePluginDatabase(SqliteDatabase database, Path applicationFile) {
        this.database = database;
        this.applicationUri = applicationFile == null ? null : applicationFile.toUri() + "?mode=ro";
    }

    @Override
    public int execute(String sql, Object... params) {
        return use(handle -> handle.execute(sql, params));
    }

    @Override
    public List<Map<String, Object>> query(String sql, Object... params) {
        return use(handle -> handle.select(sql, params).mapToMap().list().stream()
                .<Map<String, Object>>map(row -> new java.util.LinkedHashMap<>(row)).toList());
    }

    @Override
    public <T> T transaction(Supplier<T> work) {
        if (inTransaction.get() != null) {
            return work.get();
        }
        return database.jdbi().inTransaction(handle -> {
            attach(handle);
            inTransaction.set(handle);
            try {
                return work.get();
            } finally {
                inTransaction.remove();
            }
        });
    }

    private <R> R use(Function<Handle, R> action) {
        Handle current = inTransaction.get();
        if (current != null) {
            return action.apply(current);
        }
        return database.jdbi().withHandle(handle -> {
            attach(handle);
            return action.apply(handle);
        });
    }

    private void attach(Handle handle) {
        if (applicationUri != null) {
            handle.execute("ATTACH DATABASE ? AS " + APPLICATION_SCHEMA, applicationUri);
        }
    }
}
