package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.time.LocalDate;
import java.util.Objects;

/**
 * What was spent on one day.
 *
 * @param date  the day
 * @param spent the total spent, as a positive amount
 */
public record DailySpend(LocalDate date, Money spent) {

    public DailySpend {
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(spent, "spent");
    }
}
