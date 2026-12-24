package io.github.gerarc.arqueo.domain.analytics.utils;

import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.*;
import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static io.github.gerarc.arqueo.domain.analytics.utils.constants.SummaryCalculatorConstants.TOP_SIZE;

/**
 * Builds the summary report from the flow rows of a currency and range. Pure.
 */
public final class SummaryCalculator {

    private SummaryCalculator() {
    }

    public static SummaryReport calculate(SummaryQuery query, List<FlowRow> rows) {
        Currency currency = query.currency();
        Money zero = Money.zero(currency);

        Map<FlowKind, List<FlowRow>> byKind = classifyByKind(rows);
        List<FlowRow> income = byKind.get(FlowKind.INCOME);
        List<FlowRow> expense = byKind.get(FlowKind.EXPENSE);

        Money incomeSum = sum(income, zero);
        Money expenseSum = sum(expense, zero);
        FlowTotals totals = new FlowTotals(incomeSum, expenseSum, incomeSum.plus(expenseSum));

        List<FlowRow> flows = Stream.concat(income.stream(), expense.stream()).toList();
        List<MonthlyFlow> monthly = monthlyFlows(flows, zero);
        List<DailyFlow> daily = dailyFlows(flows, zero);

        List<RankedMovement> topOutflows = topMovements(expense, Comparator.comparing(FlowRow::amount));
        List<RankedMovement> topInflows = topMovements(income, Comparator.comparing(FlowRow::amount).reversed());
        List<KindVolume> volumes = kindVolumes(byKind, zero);

        return new SummaryReport(currency, query.range(), totals, monthly, daily, topOutflows, topInflows,
                volumes, positions(rows, zero), byKind.get(FlowKind.INTERNAL).size());
    }

    private static List<AccountPosition> positions(List<FlowRow> rows, Money zero) {
        Map<UUID, Map<YearMonth, Money>> perAccount = new TreeMap<>();
        rows.forEach(row -> perAccount
                .computeIfAbsent(row.accountId(), _ -> new TreeMap<>())
                .merge(YearMonth.from(row.date()), row.amount(), Money::plus));
        List<AccountPosition> positions = new ArrayList<>();
        perAccount.forEach((account, byMonth) -> {
            Money running = zero;
            List<PositionPoint> points = new ArrayList<>();
            for (Map.Entry<YearMonth, Money> entry : byMonth.entrySet()) {
                running = running.plus(entry.getValue());
                points.add(new PositionPoint(entry.getKey(), running));
            }
            positions.add(new AccountPosition(account, points));
        });
        return positions;
    }

    private static FlowTotals totalsOf(List<FlowRow> flows, Money zero) {
        Money income = zero;
        Money expense = zero;
        for (FlowRow row : flows) {
            if (row.kind() == FlowKind.INCOME) {
                income = income.plus(row.amount());
            } else {
                expense = expense.plus(row.amount());
            }
        }
        return new FlowTotals(income, expense, income.plus(expense));
    }

    private static Money sum(List<FlowRow> list, Money zero) {
        return list.stream()
                .map(FlowRow::amount)
                .reduce(zero, Money::plus);
    }

    private static RankedMovement ranked(FlowRow row) {
        return new RankedMovement(row.movementId(), row.accountId(), row.date(), row.amount(), row.description());
    }

    private static Map<FlowKind, List<FlowRow>> classifyByKind(List<FlowRow> rows) {
        Map<FlowKind, List<FlowRow>> byKind = new EnumMap<>(FlowKind.class);
        for (FlowKind kind : FlowKind.values()) {
            byKind.put(kind, new ArrayList<>());
        }
        rows.forEach(row -> byKind.get(row.kind()).add(row));
        return byKind;
    }

    private static List<MonthlyFlow> monthlyFlows(List<FlowRow> flows, Money zero) {
        return flows.stream()
                .collect(Collectors.groupingBy(r -> YearMonth.from(r.date()), TreeMap::new, Collectors.toList()))
                .entrySet().stream()
                .map(e -> new MonthlyFlow(e.getKey(), totalsOf(e.getValue(), zero)))
                .toList();
    }

    private static List<DailyFlow> dailyFlows(List<FlowRow> flows, Money zero) {
        return flows.stream()
                .collect(Collectors.groupingBy(FlowRow::date, TreeMap::new, Collectors.toList()))
                .entrySet().stream()
                .map(e -> {
                    FlowTotals t = totalsOf(e.getValue(), zero);
                    return new DailyFlow(e.getKey(), t.income(), t.expense());
                })
                .toList();
    }

    private static List<RankedMovement> topMovements(List<FlowRow> rows, Comparator<FlowRow> primaryOrder) {
        Comparator<FlowRow> tieBreaker = Comparator.comparing(FlowRow::date)
                .thenComparing(FlowRow::movementId);
        return rows.stream()
                .sorted(primaryOrder.thenComparing(tieBreaker))
                .limit(TOP_SIZE)
                .map(SummaryCalculator::ranked)
                .toList();
    }

    private static List<KindVolume> kindVolumes(Map<FlowKind, List<FlowRow>> byKind, Money zero) {
        return Arrays.stream(FlowKind.values())
                .map(kind -> {
                    List<FlowRow> list = byKind.get(kind);
                    Money volume = list.stream()
                            .map(row -> row.amount().abs())
                            .reduce(zero, Money::plus);
                    return new KindVolume(kind, list.size(), volume);
                })
                .toList();
    }
}
