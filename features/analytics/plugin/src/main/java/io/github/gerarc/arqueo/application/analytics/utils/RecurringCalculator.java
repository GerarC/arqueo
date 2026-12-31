package io.github.gerarc.arqueo.application.analytics.utils;

import java.util.Optional;
import io.github.gerarc.arqueo.domain.analytics.model.RecurringChangeKind;
import io.github.gerarc.arqueo.domain.analytics.model.RecurringChange;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.ProjectionPoint;
import io.github.gerarc.arqueo.domain.analytics.model.RecurringPayment;
import io.github.gerarc.arqueo.domain.analytics.model.RecurringReport;
import io.github.gerarc.arqueo.domain.analytics.model.RecurringVisit;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.utils.DescriptionKey;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

import static io.github.gerarc.arqueo.application.analytics.utils.constants.RecurringCalculatorConstants.PRICE_CHANGE_PERCENT;
import static io.github.gerarc.arqueo.application.analytics.utils.constants.RecurringCalculatorConstants.PRICE_BASE_VISITS;
import static io.github.gerarc.arqueo.application.analytics.utils.constants.RecurringCalculatorConstants.NEW_WINDOW_DAYS;
import static io.github.gerarc.arqueo.application.analytics.utils.constants.RecurringCalculatorConstants.*;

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
            FlowKind kind = row.kind();
            // A refund is the opposite side of a purchase, not a payment that comes back on its own.
            if ((kind == FlowKind.INCOME || kind == FlowKind.EXPENSE) && row.amount().signum() != 0
                    && row.type() != TransactionType.CARD_REFUND && !row.description().isBlank()) {
                groups.computeIfAbsent(seriesKey(row), _ -> new ArrayList<>()).add(row);
            }
        }
        List<RecurringPayment> payments = new ArrayList<>();
        List<RecurringChange> changes = new ArrayList<>();
        LocalDate oldest = rows.stream().map(FlowRow::date).min(Comparator.naturalOrder()).orElse(null);
        LocalDate asOfDate = asOf;
        for (List<FlowRow> group : groups.values().stream().flatMap(found -> series(found).stream()).toList()) {
            List<RecurringVisit> visits = visits(group.stream().sorted(Comparator.comparing(FlowRow::date)).toList());
            OptionalInt cadence = cadence(visits);
            if (cadence.isEmpty()) {
                continue;
            }
            boolean gone = stopped(visits.getLast(), cadence.getAsInt(), asOfDate);
            if (!gone) {
                payments.add(payment(group, visits, currency, cadence.getAsInt()));
            }
            // Only money going out is a charge worth warning about.
            if (group.getFirst().amount().signum() < 0) {
                changes.addAll(changes(group, visits, currency, gone, asOfDate, oldest));
            }
        }
        payments.sort(Comparator.comparingInt(RecurringPayment::occurrences).reversed()
                .thenComparing((RecurringPayment p) -> p.average().amount().abs(), Comparator.reverseOrder())
                .thenComparing(RecurringPayment::description));
        changes.sort(Comparator.comparing(RecurringChange::date).reversed()
                .thenComparing(RecurringChange::description));
        LocalDate start = asOf == null ? query.range().to() : asOf;
        return new RecurringReport(currency, payments, start, startingBalance,
                projection(payments, start, startingBalance), changes);
    }

    private static List<RecurringChange> changes(List<FlowRow> group, List<RecurringVisit> visits, Currency currency,
            boolean gone, LocalDate asOf, LocalDate oldest) {
        String description = group.stream().max(Comparator.comparing(FlowRow::date)).orElseThrow().description();
        RecurringVisit last = visits.getLast();
        Money amount = new Money(last.total().abs(), currency);
        if (gone) {
            return List.of(new RecurringChange(RecurringChangeKind.STOPPED, description, Optional.empty(), amount,
                    last.date()));
        }
        List<RecurringChange> found = new ArrayList<>();
        LocalDate first = visits.getFirst().date();
        // Without older history, everything would look new.
        if (ChronoUnit.DAYS.between(first, asOf) <= NEW_WINDOW_DAYS
                && ChronoUnit.DAYS.between(oldest, first) > NEW_WINDOW_DAYS) {
            found.add(new RecurringChange(RecurringChangeKind.NEW, description, Optional.empty(), amount, first));
        }
        List<BigDecimal> before = visits.subList(visits.size() - 1 - PRICE_BASE_VISITS, visits.size() - 1).stream()
                .map(visit -> visit.total().abs()).toList();
        BigDecimal usual = before.getLast();
        if (before.stream().allMatch(value -> !above(value, usual) && !above(usual, value))
                && above(last.total().abs(), usual)) {
            found.add(new RecurringChange(RecurringChangeKind.PRICE_UP, description,
                    Optional.of(new Money(usual, currency)), amount, last.date()));
        }
        return found;
    }

    /** Whether the value is more than the noise margin over the base. */
    private static boolean above(BigDecimal value, BigDecimal base) {
        return value.multiply(BigDecimal.valueOf(100))
                .compareTo(base.multiply(BigDecimal.valueOf(100 + PRICE_CHANGE_PERCENT))) > 0;
    }

    /** The description without digits and extra spaces, upper case, plus the direction of the money. */
    static String key(FlowRow row) {
        return DescriptionKey.of(row.description()) + (row.amount().signum() > 0 ? "|IN" : "|OUT");
    }

    /**
     * What one series has in common: the description, the direction and the category. A category of its own (given by
     * hand or by a rule with amounts) tells a rent apart from the other transfers the bank prints with the same words.
     */
    static String seriesKey(FlowRow row) {
        return key(row) + row.categoryId().map(id -> "|" + id).orElse("");
    }

    /**
     * The recurring series inside the movements of one description. All of them when they keep a rhythm together.
     * Otherwise the description says nothing about what was paid (a bank prints the same words for every transfer),
     * so each amount that comes back by itself, monthly or rarer, is a series of its own (a rent among other transfers).
     */
    static List<List<FlowRow>> series(List<FlowRow> group) {
        if (cadenceOf(group).isPresent()) {
            return List.of(group);
        }
        return group.stream()
                .collect(Collectors.groupingBy(row -> row.amount().amount().stripTrailingZeros(), LinkedHashMap::new,
                        Collectors.toList()))
                .values().stream()
                .filter(same -> {
                    OptionalInt cadence = cadenceOf(same);
                    return cadence.isPresent() && cadence.getAsInt() >= SAME_AMOUNT_MIN_CADENCE_DAYS;
                })
                .toList();
    }

    private static OptionalInt cadenceOf(List<FlowRow> rows) {
        return cadence(visits(rows.stream().sorted(Comparator.comparing(FlowRow::date)).toList()));
    }

    /**
     * The movements of one description grouped into visits: those within SAME_VISIT_DAYS of the first one of a visit
     * are one visit (several purchases at the same shop on a Friday and a Saturday are one weekly habit, not noise).
     * Each visit is its first date and the sum of its amounts.
     */
    static List<RecurringVisit> visits(List<FlowRow> sorted) {
        List<RecurringVisit> visits = new ArrayList<>();
        for (FlowRow row : sorted) {
            RecurringVisit last = visits.isEmpty() ? null : visits.getLast();
            if (last != null && ChronoUnit.DAYS.between(last.date(), row.date()) <= SAME_VISIT_DAYS) {
                visits.set(visits.size() - 1, new RecurringVisit(last.date(), last.total().add(row.amount().amount())));
            } else {
                visits.add(new RecurringVisit(row.date(), row.amount().amount()));
            }
        }
        return visits;
    }

    /**
     * The usual gap in days when the visits repeat regularly, else empty. The usual gap is the median of the gaps, so
     * one missing statement does not bend it. At least MIN_CONFORMING_PERCENT of the gaps must be a whole multiple
     * (1 to MAX_GAP_MULTIPLE, a skipped occurrence) of it within the tolerance, so an extra payment between two
     * regular ones does not hide a payroll. At least MIN_OCCURRENCES visits are needed: two never prove a rhythm.
     */
    static OptionalInt cadence(List<RecurringVisit> visits) {
        if (visits.size() < MIN_OCCURRENCES) {
            return OptionalInt.empty();
        }
        int[] gaps = new int[visits.size() - 1];
        for (int i = 0; i < gaps.length; i++) {
            gaps[i] = (int) ChronoUnit.DAYS.between(visits.get(i).date(), visits.get(i + 1).date());
        }
        int[] ordered = gaps.clone();
        Arrays.sort(ordered);
        int half = ordered.length / 2;
        int median = ordered.length % 2 == 1 ? ordered[half] : (ordered[half - 1] + ordered[half] + 1) / 2;
        if (median <= 0) {
            return OptionalInt.empty();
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

    /**
     * A movement that has not come back for more than STOPPED_AFTER_CADENCES times its usual gap, and for more than
     * MIN_STOPPED_SILENCE_DAYS, has stopped: a month or two without a payroll may be statements not imported yet.
     */
    private static boolean stopped(RecurringVisit last, int cadence, LocalDate asOf) {
        long silence = ChronoUnit.DAYS.between(last.date(), asOf);
        return silence > (long) STOPPED_AFTER_CADENCES * cadence && silence > MIN_STOPPED_SILENCE_DAYS;
    }

    private static boolean isMultipleOf(int gap, int usual) {
        for (int k = 1; k <= MAX_GAP_MULTIPLE; k++) {
            if (Math.abs(gap - (long) k * usual) * 100 <= (long) REGULARITY_TOLERANCE_PERCENT * usual) {
                return true;
            }
        }
        return false;
    }

    private static RecurringPayment payment(List<FlowRow> group, List<RecurringVisit> visits, Currency currency, int cadence) {
        FlowRow latest = group.stream().max(Comparator.comparing(FlowRow::date)).orElseThrow();
        BigDecimal total = visits.stream().map(RecurringVisit::total).reduce(BigDecimal.ZERO, BigDecimal::add);
        int digits = Math.max(currency.getDefaultFractionDigits(), 0);
        BigDecimal average = total.divide(BigDecimal.valueOf(visits.size()), digits, RoundingMode.HALF_UP);
        return new RecurringPayment(latest.description(), visits.size(), visits.getFirst().date(),
                visits.getLast().date(), new Money(average, currency), cadence, latest.categoryId());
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
