package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.exception.SqliteAdapterException;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.core.HandleCallback;
import org.jdbi.v3.core.HandleConsumer;
import org.jdbi.v3.core.JdbiException;
import org.jdbi.v3.core.argument.Argument;
import org.jdbi.v3.core.argument.ArgumentFactory;
import org.jdbi.v3.core.config.ConfigRegistry;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * The SQL access of one SQLite file, on top of Jdbi. A handle is a fresh connection with the standard pragmas and is
 * closed when the call ends. Values are stored as they always were: numbers as numbers, everything else as text
 * (identifiers, dates and money as plain text). A failure becomes a {@link SqliteAdapterException} that carries no
 * SQL text and no parameter value, which Jdbi's own messages do.
 */
public final class SqliteJdbi {

    private final Jdbi jdbi;

    SqliteJdbi(Supplier<java.sql.Connection> connections) {
        this.jdbi = Jdbi.create(connections::get);
        jdbi.registerArgument(new TextArgumentFactory());
    }

    /** Runs the work on a new handle and returns its result. */
    public <T, X extends Exception> T withHandle(HandleCallback<T, X> work) throws X {
        try {
            return jdbi.withHandle(work);
        } catch (JdbiException e) {
            throw failure(e);
        }
    }

    /** Runs the work on a new handle. */
    public <X extends Exception> void useHandle(HandleConsumer<X> work) throws X {
        try {
            jdbi.useHandle(work);
        } catch (JdbiException e) {
            throw failure(e);
        }
    }

    /** Runs the work on a new handle inside one transaction: all of it is committed, or none. */
    public <T, X extends Exception> T inTransaction(HandleCallback<T, X> work) throws X {
        try {
            return jdbi.inTransaction(work);
        } catch (JdbiException e) {
            throw failure(e);
        }
    }

    /** Wraps a Jdbi failure keeping only the SQLite error code; never the statement or its values. */
    public static SqliteAdapterException failure(Throwable e) {
        for (Throwable cause = e; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sql) {
                return new SqliteAdapterException("SQLite operation failed (error code " + sql.getErrorCode() + ")", sql);
            }
        }
        return new SqliteAdapterException("SQLite operation failed (" + e.getClass().getSimpleName() + ")", null);
    }

    /**
     * The storage format of the application: null, integers and text as they are, anything else as its text. It is
     * preparable so that it takes precedence over the prepared factories Jdbi has for dates, numbers and identifiers.
     */
    private static final class TextArgumentFactory implements ArgumentFactory.Preparable {
        @Override
        public Optional<Function<Object, Argument>> prepare(Type type, ConfigRegistry config) {
            if (type instanceof Class<?> raw && (raw == Integer.class || raw == Long.class || raw == String.class
                    || raw == int.class || raw == long.class)) {
                return Optional.empty();
            }
            return Optional.of(TextArgumentFactory::argumentFor);
        }

        private static Argument argumentFor(Object value) {
            return switch (value) {
                case null -> (position, statement, context) -> statement.setNull(position, Types.NULL);
                case Integer number -> (position, statement, context) -> statement.setInt(position, number);
                case Long number -> (position, statement, context) -> statement.setLong(position, number);
                case BigDecimal number -> (position, statement, context) ->
                        statement.setString(position, number.toPlainString());
                case Enum<?> constant -> (position, statement, context) -> statement.setString(position, constant.name());
                default -> (position, statement, context) -> statement.setString(position, value.toString());
            };
        }
    }
}
