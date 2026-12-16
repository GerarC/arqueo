package io.github.gerarc.arqueo.domain.movement.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * One place a movement appears: a line of a stored statement.
 *
 * @param source        the file, page and line
 * @param statementFrom first day of the period of the statement
 * @param description   the description as this statement prints it
 * @param balanceAfter  the balance after the line, when the statement prints one
 */
public record MovementSourceDetail(SourceRef source, LocalDate statementFrom, String description,
        Optional<Money> balanceAfter) {

    public MovementSourceDetail {
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(statementFrom, "statementFrom");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(balanceAfter, "balanceAfter");
    }
}
