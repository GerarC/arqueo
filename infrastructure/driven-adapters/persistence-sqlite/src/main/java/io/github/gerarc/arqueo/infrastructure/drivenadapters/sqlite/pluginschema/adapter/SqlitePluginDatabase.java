package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.pluginschema.adapter;

import io.github.gerarc.arqueo.domain.shared.spi.PluginDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.exception.SqliteAdapterException;

import java.sql.Connection;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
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
    private final ThreadLocal<Connection> inTransaction = new ThreadLocal<>();

    SqlitePluginDatabase(SqliteDatabase database, java.nio.file.Path applicationFile) {
        this.database = database;
        this.applicationUri = applicationFile == null ? null : applicationFile.toUri() + "?mode=ro";
    }

    @Override
    public int execute(String sql, Object... params) {
        return use(connection -> Jdbc.update(connection, sql, params));
    }

    @Override
    public List<Map<String, Object>> query(String sql, Object... params) {
        return use(connection -> Jdbc.query(connection, sql, rs -> {
            ResultSetMetaData meta = rs.getMetaData();
            Map<String, Object> row = new LinkedHashMap<>();
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                row.put(meta.getColumnLabel(i), rs.getObject(i));
            }
            return row;
        }, params));
    }

    @Override
    public <T> T transaction(Supplier<T> work) {
        if (inTransaction.get() != null) {
            return work.get();
        }
        try (Connection connection = open()) {
            inTransaction.set(connection);
            return Jdbc.inTransaction(connection, work::get);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        } finally {
            inTransaction.remove();
        }
    }

    private <R> R use(Function<Connection, R> action) {
        Connection current = inTransaction.get();
        if (current != null) {
            return action.apply(current);
        }
        try (Connection connection = open()) {
            return action.apply(connection);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    private Connection open() {
        Connection connection = database.connect();
        if (applicationUri != null) {
            try {
                Jdbc.execute(connection, "ATTACH DATABASE ? AS " + APPLICATION_SCHEMA, applicationUri);
            } catch (RuntimeException e) {
                try {
                    connection.close();
                } catch (SQLException ignored) {
                    // the original failure is the one to report
                }
                throw new SqliteAdapterException("Cannot attach the application data", e);
            }
        }
        return connection;
    }
}
