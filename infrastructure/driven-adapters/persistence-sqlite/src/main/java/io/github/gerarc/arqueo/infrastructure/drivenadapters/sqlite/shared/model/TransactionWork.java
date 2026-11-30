package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.model;

import java.sql.SQLException;

/** Work done inside a transaction. */
@FunctionalInterface
public interface TransactionWork<T> {
    T run() throws SQLException;
}
