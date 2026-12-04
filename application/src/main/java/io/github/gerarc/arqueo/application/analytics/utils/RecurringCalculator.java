package io.github.gerarc.arqueo.application.analytics.utils;

import static io.github.gerarc.arqueo.application.analytics.utils.constants.RecurringCalculatorConstants.MAX_CADENCE_DAYS;
import static io.github.gerarc.arqueo.application.analytics.utils.constants.RecurringCalculatorConstants.MAX_GAP_MULTIPLE;
import static io.github.gerarc.arqueo.application.analytics.utils.constants.RecurringCalculatorConstants.MIN_CADENCE_DAYS;
import static io.github.gerarc.arqueo.application.analytics.utils.constants.RecurringCalculatorConstants.MIN_CONFORMING_PERCENT;
import static io.github.gerarc.arqueo.application.analytics.utils.constants.RecurringCalculatorConstants.MIN_OCCURRENCES;
import static io.github.gerarc.arqueo.application.analytics.utils.constants.RecurringCalculatorConstants.MIN_STANDARD_SLACK_DAYS;
import static io.github.gerarc.arqueo.application.analytics.utils.constants.RecurringCalculatorConstants.PROJECTION_DAYS;
import static io.github.gerarc.arqueo.application.analytics.utils.constants.RecurringCalculatorConstants.REGULARITY_TOLERANCE_PERCENT;
import static io.github.gerarc.arqueo.application.analytics.utils.constants.RecurringCalculatorConstants.STANDARD_CADENCES;
import static io.github.gerarc.arqueo.application.analytics.utils.constants.RecurringCalculatorConstants.STANDARD_TOLERANCE_PERCENT;

import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.ProjectionPoint;
import io.github.gerarc.arqueo.domain.analytics.model.RecurringPayment;
import io.github.gerarc.arqueo.domain.analytics.model.RecurringReport;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.utils.DescriptionKey;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Currency;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

/** Finds the recurring movements and projects the balance from them. Pure. */
public final class RecurringCalculator {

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
            // A refund is the opposite side of a purchase, not a payment that comes back on its own.
            if ((kind == FlowKind.INCOME || kind == FlowKind.EXPENSE) && row.amount().signum() != 0
                    && row.type() != TransactionType.CARD_REFUND && !row.description().isBlank()) {
                groups.computeIfAbsent(key(row), _ -> new ArrayList<>()).add(row);
            }
        }
        List<RecurringPayment> payments = new ArrayList<>();
        for (List<FlowRow> group : groups.values()) {
            List<FlowRow> sorted = group.stream().sorted(Comparator.comparing(FlowRow::date)).toList();
            OptionalInt cadence = cadence(sorted);
            if (cadence.isPresent()) {
                payments.add(payment(sorted, currency, cadence.getAsInt()));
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
        return DescriptionKey.of(row.description()) + (row.amount().signum() > 0 ? "|IN" : "|OUT");
    }

    /**
     * The usual gap in days when the dates repeat regularly, else empty. The usual gap is the median of the gaps, so
     * one missing statement does not bend it. At least MIN_CONFORMING_PERCENT of the gaps must be a whole multiple
     * (1 to MAX_GAP_MULTIPLE, a skipped occurrence) of it within the tolerance, so an extra payment between two
     * regular ones does not hide a payroll. Three occurrences prove a rhythm; two only count when their single gap
     * is a standard cadence (weekly, fortnightly, monthly, yearly). Several on the same day never repeat.
     */
    static OptionalInt cadence(List<FlowRow> sorted) {
        int[] gaps = new int[sorted.size() - 1];
        for (int i = 0; i < gaps.length; i++) {
            gaps[i] = (int) ChronoUnit.DAYS.between(sorted.get(i).date(), sorted.get(i + 1).date());
        }
        if (gaps.length == 0) {
            return OptionalInt.empty();
        }
        int[] ordered = gaps.clone();
        Arrays.sort(ordered);
        int half = ordered.length / 2;
        int median = ordered.length % 2 == 1 ? ordered[half] : (ordered[half - 1] + ordered[half] + 1) / 2;
        if (median <= 0) {
            return OptionalInt.empty();
        }
        if (sorted.size() < MIN_OCCURRENCES) {
            return isStandard(median) ? OptionalInt.of(median) : OptionalInt.empty();
        }
        int conforming = 0;
        for (int gap : gaps) {
            if (isMultipleOf(gap, median)) {
                conforming++;
            }
        }
        return conforming * 100 >= MIN_CONFORMING_PERCENT * gaps.length ? OptionalInt.of(median)
                : OptionalInt.empty();
    }

    private static boolean isMultipleOf(int gap, int usual) {
        for (int k = 1; k <= MAX_GAP_MULTIPLE; k++) {
            if (Math.abs(gap - (long) k * usual) * 100 <= (long) REGULARITY_TOLERANCE_PERCENT * usual) {
                return true;
            }
        }
        return false;
    }

    private static boolean isStandard(int gap) {
        for (int standard : STANDARD_CADENCES) {
            int slack = Math.max(MIN_STANDARD_SLACK_DAYS, standard * STANDARD_TOLERANCE_PERCENT / 100);
            if (Math.abs(gap - standard) <= slack) {
                return true;
            }
        }
        return false;
    }

    private static RecurringPayment payment(List<FlowRow> sorted, Currency currency, int cadence) {
        FlowRow first = sorted.getFirst();
        FlowRow last = sorted.getLast();
        BigDecimal total = sorted.stream().map(row -> row.amount().amount()).reduce(BigDecimal.ZERO, BigDecimal::add);
        int digits = Math.max(currency.getDefaultFractionDigits(), 0);
        BigDecimal average = total.divide(BigDecimal.valueOf(sorted.size()), digits, RoundingMode.HALF_UP);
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
