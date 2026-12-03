package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.exception.SqliteAdapterException;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.model.RowMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.model.TransactionWork;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** Small helpers over plain JDBC: bound parameters, queries, updates and transactions. */
public final class Jdbc {

    private Jdbc() {
    }

    /** Runs a statement with bound parameters. */
    public static void execute(Connection connection, String sql, Object... params) {
        update(connection, sql, params);
    }

    /** Runs a statement with bound parameters and returns the number of affected rows. */
    public static int update(Connection connection, String sql, Object... params) {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            return statement.executeUpdate();
        } catch (SQLException e) {
            throw failure(e);
        }
    }

    /** Runs a query with bound parameters and maps every row. */
    public static <T> List<T> query(Connection connection, String sql, RowMapper<T> mapper, Object... params) {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, params);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<T> rows = new ArrayList<>();
                while (resultSet.next()) {
                    rows.add(mapper.map(resultSet));
                }
                return rows;
            }
        } catch (SQLException e) {
            throw failure(e);
        }
    }

    /** Runs the work in one transaction: commit when it returns, rollback when it throws. */
    public static <T> T inTransaction(Connection connection, TransactionWork<T> work) {
        try {
            boolean previous = connection.getAutoCommit();
            connection.setAutoCommit(false);
            return makeTransaction(connection, work, previous);
        } catch (SQLException e) {
            throw failure(e);
        }
    }

    private static <T> T makeTransaction(Connection connection, TransactionWork<T> work, boolean previous) throws SQLException {
        try {
            T result = work.run();
            connection.commit();
            return result;
        } catch (SQLException | RuntimeException e) {
            System.Logger log = System.getLogger(Jdbc.class.getName());
            log.log(System.Logger.Level.ERROR, "Transaction rolled back: {0}, SQLState {1}",
                    e.getClass().getSimpleName(), e instanceof SQLException sql ? sql.getSQLState() : "n/a");
            rollbackQuietly(connection);
            throw e;
        } finally {
            connection.setAutoCommit(previous);
        }
    }

    /** Wraps an {@code SQLException} without any parameter value. */
    public static SqliteAdapterException failure(SQLException e) {
        return new SqliteAdapterException("SQLite operation failed (error code " + e.getErrorCode() + ")", e);
    }

    private static void rollbackQuietly(Connection connection) {
        try {
            connection.rollback();
        } catch (SQLException _) {
            // The original failure is the one worth reporting.
        }
    }

    private static void bind(PreparedStatement statement, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object value = params[i];
            int index = i + 1;
            switch (value) {
                case null -> statement.setNull(index, Types.NULL);
                case Integer number -> statement.setInt(index, number);
                case Long number -> statement.setLong(index, number);
                case BigDecimal number -> statement.setString(index, number.toPlainString());
                case Enum<?> constant -> statement.setString(index, constant.name());
                default -> statement.setString(index, value.toString());
            }
        }
    }
}
