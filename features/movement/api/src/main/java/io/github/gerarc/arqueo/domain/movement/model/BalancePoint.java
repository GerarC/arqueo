package io.github.gerarc.arqueo.domain.movement.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;

import java.time.LocalDate;
import java.util.Objects;

/**
 * The balance of an account at the end of a day, with the place it comes from.
 *
 * @param date    the day
 * @param balance the balance
 * @param source  where the figure was read (or the last line that produced it)
 */
public record BalancePoint(LocalDate date, Money balance, SourceRef source) {

    public BalancePoint {
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(balance, "balance");
        Objects.requireNonNull(source, "source");
    }
}
