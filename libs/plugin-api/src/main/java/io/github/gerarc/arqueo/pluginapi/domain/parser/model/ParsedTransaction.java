package io.github.gerarc.arqueo.pluginapi.domain.parser.model;

import java.util.Optional;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * One movement of a statement.
 *
 * @param date        the day of the movement
 * @param amount      signed: negative leaves the account
 * @param description the description as the document prints it
 * @param kind        what the movement is
 * @param at          where the row was read
 * @param detail      what else a card statement prints on the line (contract 4)
 */
public record ParsedTransaction(LocalDate date, BigDecimal amount, String description, MovementKind kind,
        Position at, Optional<ParsedLineDetail> detail) {

    public ParsedTransaction {
        Objects.requireNonNull(detail, "detail");
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(at, "at");
    }

    /** A movement with nothing else on its line. */
    public ParsedTransaction(LocalDate date, BigDecimal amount, String description, MovementKind kind, Position at) {
        this(date, amount, description, kind, at, Optional.empty());
    }

    /** A movement whose kind follows its sign: income when it is positive, expense otherwise. */
    public ParsedTransaction(LocalDate date, BigDecimal amount, String description, Position at) {
        this(date, amount, description, amount.signum() > 0 ? MovementKind.INCOME : MovementKind.EXPENSE, at);
    }
}
