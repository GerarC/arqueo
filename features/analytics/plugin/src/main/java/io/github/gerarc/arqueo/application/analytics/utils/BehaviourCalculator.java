package io.github.gerarc.arqueo.application.analytics.utils;

import java.util.stream.Collectors;
import java.util.Comparator;
import io.github.gerarc.arqueo.domain.analytics.model.*;
import io.github.gerarc.arqueo.domain.analytics.model.BehaviourReport;
import io.github.gerarc.arqueo.domain.analytics.model.DailySpend;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.analytics.model.WeekdaySpend;
import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

import static io.github.gerarc.arqueo.application.analytics.utils.constants.BehaviourCalculatorConstants.FIRST_FORTNIGHT_LAST_DAY;

/** Builds the behaviour report from the flow rows of a currency and range. Pure. */
public final class BehaviourCalculator {

    private BehaviourCalculator() {
    }

    public static BehaviourReport calculate(SummaryQuery query, List<FlowRow> rows) {
        Currency currency = query.currency();
        Map<DayOfWeek, BigDecimal> weekdayTotal = new EnumMap<>(DayOfWeek.class);
        Map<DayOfWeek, Integer> weekdayCount = new EnumMap<>(DayOfWeek.class);
        Map<LocalDate, BigDecimal> perDay = new TreeMap<>();
        BigDecimal first = BigDecimal.ZERO;
        BigDecimal second = BigDecimal.ZERO;
        for (FlowRow row : rows) {
            if (row.kind() != FlowKind.EXPENSE || row.amount().signum() == 0) {
                continue;
            }
            // Signed, like the summary and the profile: a refund (positive expense row) lowers what was spent.
            BigDecimal spent = row.amount().amount().negate();
            weekdayTotal.merge(row.date().getDayOfWeek(), spent, BigDecimal::add);
            if (spent.signum() > 0) {
                weekdayCount.merge(row.date().getDayOfWeek(), 1, Integer::sum);
            }
            perDay.merge(row.date(), spent, BigDecimal::add);
            if (row.date().getDayOfMonth() <= FIRST_FORTNIGHT_LAST_DAY) {
                first = first.add(spent);
            } else {
                second = second.add(spent);
            }
        }
        List<WeekdaySpend> weekdays = new ArrayList<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            weekdays.add(new WeekdaySpend(day, new Money(weekdayTotal.getOrDefault(day, BigDecimal.ZERO), currency),
                    weekdayCount.getOrDefault(day, 0)));
        }
        List<DailySpend> days = new ArrayList<>();
        perDay.forEach((date, spent) -> days.add(new DailySpend(date, new Money(spent, currency))));
        BigDecimal fixed = fixed(rows);
        return new BehaviourReport(currency, weekdays, new Money(first, currency), new Money(second, currency),
                days, new Money(fixed, currency), new Money(first.add(second).subtract(fixed), currency));
    }

    /** What was spent on descriptions that keep a rhythm, by the rule of the recurring movements. */
    private static BigDecimal fixed(List<FlowRow> rows) {
        return rows.stream()
                .filter(row -> row.kind() == FlowKind.EXPENSE && row.amount().signum() < 0
                        && !row.description().isBlank())
                .collect(Collectors.groupingBy(RecurringCalculator::key)).values().stream()
                .filter(group -> RecurringCalculator.cadence(RecurringCalculator.visits(group.stream()
                        .sorted(Comparator.comparing(FlowRow::date)).toList())).isPresent())
                .flatMap(List::stream)
                .map(row -> row.amount().amount().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
