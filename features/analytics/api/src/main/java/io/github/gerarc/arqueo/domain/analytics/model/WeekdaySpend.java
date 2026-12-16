package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.time.DayOfWeek;
import java.util.Objects;

/**
 * What was spent on one day of the week.
 *
 * @param day   the day of the week
 * @param spent the total spent, as a positive amount
 * @param count how many expenses it adds up
 */
public record WeekdaySpend(DayOfWeek day, Money spent, int count) {

    public WeekdaySpend {
        Objects.requireNonNull(day, "day");
        Objects.requireNonNull(spent, "spent");
    }
}
