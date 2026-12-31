package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.DateRange;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import static io.github.gerarc.arqueo.domain.analytics.utils.constants.SummaryReportConstants.FRACTION_SCALE;

/** Everything the summary view shows for one currency and range. Amounts are in the report currency. */
public record SummaryReport(Currency currency, DateRange range, FlowTotals totals, List<MonthlyFlow> monthly,
        List<DailyFlow> daily, List<RankedMovement> topOutflows, List<RankedMovement> topInflows,
        List<KindVolume> volumeByKind, List<AccountPosition> positions, int internalCount) {

    /** The share of the income that was not spent: net divided by income; empty when there is no income. */
    public Optional<BigDecimal> savingsRate() {
        BigDecimal income = totals.income().amount();
        if (income.signum() <= 0) {
            return Optional.empty();
        }
        return Optional.of(totals.net().amount().divide(income, FRACTION_SCALE, RoundingMode.HALF_UP));
    }

    /**
     * The last two months that ended on or before the day up to which the data is complete, so a month that is only
     * partly covered by statements is never compared; without that day every month counts.
     */
    public Optional<MonthComparison> lastComparison(LocalDate completeUntil) {
        List<MonthlyFlow> full = completeUntil == null ? monthly
                : monthly.stream().filter(flow -> !flow.month().atEndOfMonth().isAfter(completeUntil)).toList();
        return full.size() < 2 ? Optional.empty()
                : Optional.of(new MonthComparison(full.get(full.size() - 2), full.get(full.size() - 1)));
    }

    /** Change of the income of the last month against the month before, as a fraction. */
    public Optional<BigDecimal> incomeChange() {
        return change(flow -> flow.income().amount());
    }

    /** Change of the spending of the last month against the month before, as a fraction (positive: spent more). */
    public Optional<BigDecimal> expenseChange() {
        return change(flow -> flow.expense().amount().abs());
    }

    /** Change of the net of the last month against the month before, as a fraction of the previous magnitude. */
    public Optional<BigDecimal> netChange() {
        return change(flow -> flow.net().amount());
    }

    /**
     * (last - previous) / |previous| for the last two months of the report; empty with fewer than two months or
     * when the previous month is zero. The months are consecutive in the list but not necessarily in the calendar.
     */
    private Optional<BigDecimal> change(Function<FlowTotals, BigDecimal> figure) {
        if (monthly.size() < 2) {
            return Optional.empty();
        }
        BigDecimal last = figure.apply(monthly.get(monthly.size() - 1).totals());
        BigDecimal previous = figure.apply(monthly.get(monthly.size() - 2).totals());
        if (previous.signum() == 0) {
            return Optional.empty();
        }
        return Optional.of(last.subtract(previous).divide(previous.abs(), FRACTION_SCALE, RoundingMode.HALF_UP));
    }
}
