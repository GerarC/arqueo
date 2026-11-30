package io.github.gerarc.arqueo.application.analytics.utils;

import static io.github.gerarc.arqueo.application.analytics.utils.constants.SummaryCalculatorConstants.TOP_SIZE;

import io.github.gerarc.arqueo.domain.analytics.model.AccountPosition;
import io.github.gerarc.arqueo.domain.analytics.model.DailyFlow;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.FlowTotals;
import io.github.gerarc.arqueo.domain.analytics.model.KindVolume;
import io.github.gerarc.arqueo.domain.analytics.model.MonthlyFlow;
import io.github.gerarc.arqueo.domain.analytics.model.PositionPoint;
import io.github.gerarc.arqueo.domain.analytics.model.RankedMovement;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryReport;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Currency;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/** Builds the summary report from the flow rows of a currency and range. Pure. */
public final class SummaryCalculator {

    private SummaryCalculator() {
    }

    public static SummaryReport calculate(SummaryQuery query, List<FlowRow> rows) {
        Currency currency = query.currency();
        Money zero = Money.zero(currency);
        Map<FlowKind, List<FlowRow>> byKind = new EnumMap<>(FlowKind.class);
        for (FlowKind kind : FlowKind.values()) {
            byKind.put(kind, new ArrayList<>());
        }
        for (FlowRow row : rows) {
            byKind.get(FlowClassifier.classify(row)).add(row);
        }
        List<FlowRow> income = byKind.get(FlowKind.INCOME);
        List<FlowRow> expense = byKind.get(FlowKind.EXPENSE);

        Money incomeSum = sum(income, zero);
        Money expenseSum = sum(expense, zero);
        FlowTotals totals = new FlowTotals(incomeSum, expenseSum, incomeSum.plus(expenseSum));

        List<FlowRow> flows = new ArrayList<>(income);
        flows.addAll(expense);

        Map<YearMonth, List<FlowRow>> months = new TreeMap<>();
        Map<LocalDate, List<FlowRow>> days = new TreeMap<>();
        for (FlowRow row : flows) {
            months.computeIfAbsent(YearMonth.from(row.date()), _ -> new ArrayList<>()).add(row);
            days.computeIfAbsent(row.date(), _ -> new ArrayList<>()).add(row);
        }
        List<MonthlyFlow> monthly = new ArrayList<>();
        months.forEach((month, list) -> monthly.add(new MonthlyFlow(month, totalsOf(list, zero))));
        List<DailyFlow> daily = new ArrayList<>();
        days.forEach((day, list) -> {
            FlowTotals t = totalsOf(list, zero);
            daily.add(new DailyFlow(day, t.income(), t.expense()));
        });

        Comparator<FlowRow> tie = Comparator.comparing(FlowRow::date).thenComparing(FlowRow::movementId);
        Comparator<FlowRow> byAmount = Comparator.comparing(r -> r.amount().amount());
        List<RankedMovement> topOutflows = expense.stream()
                .sorted(byAmount.thenComparing(tie))
                .limit(TOP_SIZE).map(SummaryCalculator::ranked).toList();
        List<RankedMovement> topInflows = income.stream()
                .sorted(byAmount.reversed().thenComparing(tie))
                .limit(TOP_SIZE).map(SummaryCalculator::ranked).toList();

        List<KindVolume> volumes = new ArrayList<>();
        for (FlowKind kind : FlowKind.values()) {
            List<FlowRow> list = byKind.get(kind);
            Money volume = zero;
            for (FlowRow row : list) {
                volume = volume.plus(new Money(row.amount().amount().abs(), currency));
            }
            volumes.add(new KindVolume(kind, list.size(), volume));
        }

        return new SummaryReport(currency, query.range(), totals, monthly, daily, topOutflows, topInflows,
                volumes, positions(rows, zero), byKind.get(FlowKind.INTERNAL).size());
    }

    private static List<AccountPosition> positions(List<FlowRow> rows, Money zero) {
        Map<UUID, Map<YearMonth, Money>> perAccount = new TreeMap<>();
        for (FlowRow row : rows) {
            perAccount.computeIfAbsent(row.accountId(), _ -> new TreeMap<>())
                    .merge(YearMonth.from(row.date()), row.amount(), Money::plus);
        }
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
            if (FlowClassifier.classify(row) == FlowKind.INCOME) {
                income = income.plus(row.amount());
            } else {
                expense = expense.plus(row.amount());
            }
        }
        return new FlowTotals(income, expense, income.plus(expense));
    }

    private static Money sum(List<FlowRow> list, Money zero) {
        Money total = zero;
        for (FlowRow row : list) {
            total = total.plus(row.amount());
        }
        return total;
    }

    private static RankedMovement ranked(FlowRow row) {
        return new RankedMovement(row.movementId(), row.accountId(), row.date(), row.amount(), row.description());
    }
}
