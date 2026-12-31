package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.util.Currency;
import java.util.List;
import java.util.Objects;

/**
 * When the money is spent: by day of the week, by half of the month and day by day. Only expenses count
 * (internal transfers, card payments and investments do not), and amounts are positive.
 *
 * @param currency        the currency of the ledger
 * @param weekdays        the seven days of the week, Monday first
 * @param firstFortnight  spent from the 1st to the 15th of each month
 * @param secondFortnight spent from the 16th to the end of each month
 * @param fixed           spent on charges that come back regularly
 * @param variable        everything else spent
 * @param days            what was spent on each day that has expenses, oldest first
 */
public record BehaviourReport(Currency currency, List<WeekdaySpend> weekdays, Money firstFortnight,
        Money secondFortnight, List<DailySpend> days, Money fixed, Money variable) {

    public BehaviourReport {
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(firstFortnight, "firstFortnight");
        Objects.requireNonNull(secondFortnight, "secondFortnight");
        Objects.requireNonNull(fixed, "fixed");
        Objects.requireNonNull(variable, "variable");
        weekdays = List.copyOf(weekdays);
        days = List.copyOf(days);
    }

    /** Whether there is no expense at all. */
    public boolean empty() {
        return days.isEmpty();
    }
}
