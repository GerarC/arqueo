package io.github.gerarc.arqueo.application.analytics.utils;

import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.ProjectionPoint;
import io.github.gerarc.arqueo.domain.analytics.model.RecurringPayment;
import io.github.gerarc.arqueo.domain.analytics.model.RecurringReport;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Currency;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** Finds the recurring movements and projects the balance from them. Pure. */
public final class RecurringCalculator {

    /** How many days after the last movement the projection covers. */
    public static final int PROJECTION_DAYS = 90;
    /** Movements that come back more often than this many days are not projected (too noisy). */
    static final int MIN_CADENCE_DAYS = 5;
    /** Movements that come back less often than this many days are not projected (too rare to trust). */
    static final int MAX_CADENCE_DAYS = 65;

    private static final Pattern DIGITS = Pattern.compile("\\d+");
    private static final Pattern SPACES = Pattern.compile("\\s+");

    private RecurringCalculator() {
    }

    public static RecurringReport calculate(SummaryQuery query, List<FlowRow> rows, Money startingBalance) {
        Currency currency = query.currency();
        Map<String, List<FlowRow>> groups = new LinkedHashMap<>();
        LocalDate asOf = null;
        for (FlowRow row : rows) {
            if (asOf == null || row.date().isAfter(asOf)) {
                asOf = row.date();
            }
            FlowKind kind = FlowClassifier.classify(row);
            if ((kind == FlowKind.INCOME || kind == FlowKind.EXPENSE) && row.amount().signum() != 0
                    && !row.description().isBlank()) {
                groups.computeIfAbsent(key(row), k -> new ArrayList<>()).add(row);
            }
        }
        List<RecurringPayment> payments = new ArrayList<>();
        for (List<FlowRow> group : groups.values()) {
            if (group.size() >= 2) {
                payments.add(payment(group, currency));
            }
        }
        payments.sort(Comparator.comparingInt(RecurringPayment::occurrences).reversed()
                .thenComparing((RecurringPayment p) -> p.average().amount().abs(), Comparator.reverseOrder())
                .thenComparing(RecurringPayment::description));
        LocalDate start = asOf == null ? query.range().to() : asOf;
        return new RecurringReport(currency, payments, start, startingBalance,
                projection(payments, start, startingBalance));
    }

    /** The description without digits and extra spaces, upper case, plus the direction of the money. */
    static String key(FlowRow row) {
        String text = SPACES.matcher(DIGITS.matcher(row.description()).replaceAll("#")).replaceAll(" ").trim();
        return text.toUpperCase(java.util.Locale.ROOT) + (row.amount().signum() > 0 ? "|IN" : "|OUT");
    }

    private static RecurringPayment payment(List<FlowRow> group, Currency currency) {
        List<FlowRow> sorted = group.stream().sorted(Comparator.comparing(FlowRow::date)).toList();
        FlowRow first = sorted.getFirst();
        FlowRow last = sorted.getLast();
        BigDecimal total = sorted.stream().map(row -> row.amount().amount()).reduce(BigDecimal.ZERO, BigDecimal::add);
        int digits = Math.max(currency.getDefaultFractionDigits(), 0);
        BigDecimal average = total.divide(BigDecimal.valueOf(sorted.size()), digits, RoundingMode.HALF_UP);
        long span = ChronoUnit.DAYS.between(first.date(), last.date());
        int cadence = (int) Math.round((double) span / (sorted.size() - 1));
        return new RecurringPayment(last.description(), sorted.size(), first.date(), last.date(),
                new Money(average, currency), cadence);
    }

    private static List<ProjectionPoint> projection(List<RecurringPayment> payments, LocalDate asOf,
            Money startingBalance) {
        Map<LocalDate, BigDecimal> events = new HashMap<>();
        LocalDate end = asOf.plusDays(PROJECTION_DAYS);
        for (RecurringPayment payment : payments) {
            int cadence = payment.cadenceDays();
            if (cadence < MIN_CADENCE_DAYS || cadence > MAX_CADENCE_DAYS) {
                continue;
            }
            LocalDate next = payment.last().plusDays(cadence);
            while (!next.isAfter(asOf)) {
                next = next.plusDays(cadence);
            }
            for (; !next.isAfter(end); next = next.plusDays(cadence)) {
                events.merge(next, payment.average().amount(), BigDecimal::add);
            }
        }
        List<ProjectionPoint> points = new ArrayList<>();
        BigDecimal balance = startingBalance.amount();
        for (int day = 1; day <= PROJECTION_DAYS; day++) {
            LocalDate date = asOf.plusDays(day);
            balance = balance.add(events.getOrDefault(date, BigDecimal.ZERO));
            points.add(new ProjectionPoint(date, new Money(balance, startingBalance.currency())));
        }
        return points;
    }
}
