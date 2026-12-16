package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.pluginschema;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** Test helper: the table names of a database. */
final class SqliteDatabaseTables {

    private SqliteDatabaseTables() {
    }

    static List<String> names(SqliteDatabase database) {
        try (Connection connection = database.connect()) {
            return Jdbc.query(connection, "SELECT name FROM sqlite_master WHERE type = 'table'", rs -> rs.getString(1));
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }
}
