package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.pluginschema;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.util.List;

/** Test helper: the table names of a database. */
final class SqliteDatabaseTables {

    private SqliteDatabaseTables() {
    }

    static List<String> names(SqliteDatabase database) {
        return database.jdbi().withHandle(handle ->
                handle.select("SELECT name FROM sqlite_master WHERE type = 'table'").mapTo(String.class).list());
    }
}
