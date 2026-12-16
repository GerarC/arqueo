package io.github.gerarc.arqueo.domain.importing.model;

import io.github.gerarc.arqueo.domain.statement.model.MovementKey;
import io.github.gerarc.arqueo.domain.statement.model.Statement;

import java.util.List;
import java.util.Objects;

/**
 * One statement of an imported document, ready to be stored.
 *
 * @param ordinal   position of the statement inside the document, from 0 (one document yields one statement per
 *                  currency section)
 * @param statement the parsed statement
 * @param keys      one movement key per transaction of the statement, in the same order
 */
public record ImportedStatement(int ordinal, Statement statement, List<MovementKey> keys) {

    public ImportedStatement {
        if (ordinal < 0) {
            throw new IllegalArgumentException("ordinal is 0-based");
        }
        Objects.requireNonNull(statement, "statement");
        keys = List.copyOf(keys);
        if (keys.size() != statement.transactions().size()) {
            throw new IllegalArgumentException("keys must have one entry per transaction");
        }
    }
}
