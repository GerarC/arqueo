package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Plain JDBC reads and writes used by the tests to look at the database file directly, bypassing the adapters
 * under test. Each call opens and closes its own connection.
 */
public final class Sql {

    private Sql() {
    }

    /** The first column of every row, as text. */
    public static List<String> column(SqliteDatabase database, String sql, Object... params) {
        try (Connection connection = database.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<String> values = new ArrayList<>();
                while (resultSet.next()) {
                    values.add(resultSet.getString(1));
                }
                return values;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Test query failed: " + sql, e);
        }
    }

    /** The single value of a one-row query. */
    public static String text(SqliteDatabase database, String sql, Object... params) {
        List<String> values = column(database, sql, params);
        if (values.size() != 1) {
            throw new IllegalStateException("Expected one row, got " + values.size() + ": " + sql);
        }
        return values.get(0);
    }

    public static long count(SqliteDatabase database, String sql, Object... params) {
        return Long.parseLong(text(database, sql, params));
    }

    public static void execute(SqliteDatabase database, String sql, Object... params) {
        try (Connection connection = database.connect();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Test statement failed: " + sql, e);
        }
    }

    private static void bind(PreparedStatement statement, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            statement.setObject(i + 1, params[i]);
        }
    }
}
