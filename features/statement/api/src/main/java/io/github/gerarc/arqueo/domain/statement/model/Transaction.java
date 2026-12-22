package io.github.gerarc.arqueo.domain.statement.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * One movement of a statement.
 *
 * @param date         the day of the movement
 * @param amount       signed amount: negative leaves the account
 * @param description  the description exactly as the document prints it
 * @param type         the kind of movement
 * @param category     translatable category key or free text, when assigned
 * @param balanceAfter the running balance printed on the same row, when the format has one
 * @param source       where the row was read from
 */
public record Transaction(
        LocalDate date,
        Money amount,
        String description,
        TransactionType type,
        Optional<String> category,
        Optional<Money> balanceAfter,
        SourceRef source,
        Optional<LineDetail> detail) {

    /** A line without anything but the movement. */
    public Transaction(LocalDate date, Money amount, String description, TransactionType type,
            Optional<String> category, Optional<Money> balanceAfter, SourceRef source) {
        this(date, amount, description, type, category, balanceAfter, source, Optional.empty());
    }

    public Transaction {
        Objects.requireNonNull(detail, "detail");
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(balanceAfter, "balanceAfter");
        Objects.requireNonNull(source, "source");
    }
}
