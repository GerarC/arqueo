package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.exception;


/**
 * Unchecked failure of the SQLite adapter. The message never carries SQL parameter values; the cause is the
 * original {@code SQLException}, which only names tables and columns.
 */
public class SqliteAdapterException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public SqliteAdapterException(String message, Throwable cause) {
        super(message, cause);
    }

    public SqliteAdapterException(String message) {
        super(message);
    }
}
