package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.time.LocalDate;
import java.util.Objects;

/**
 * The projected balance at the end of one day.
 *
 * @param date    the day
 * @param balance the projected balance
 */
public record ProjectionPoint(LocalDate date, Money balance) {

    public ProjectionPoint {
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(balance, "balance");
    }
}
