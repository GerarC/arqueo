package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;

/**
 * What the summary view shows for one currency and range. Chart values are plain doubles (the charts need them); the
 * amounts of the cards and tables stay {@link BigDecimal} so the view formats them with its own formats.
 */
public record SummaryVm(Currency currency, boolean empty, BigDecimal income, BigDecimal expense, BigDecimal net,
        int internalCount, List<MonthVm> months, List<DayVm> days, List<PositionVm> positions,
        List<RankedVm> outflows, List<RankedVm> inflows, List<KindVm> kinds, InsightsVm insights) {

    public SummaryVm {
        months = List.copyOf(months);
        days = List.copyOf(days);
        positions = List.copyOf(positions);
        outflows = List.copyOf(outflows);
        inflows = List.copyOf(inflows);
        kinds = List.copyOf(kinds);
    }

    /**
     * Figures derived from the totals, in percent; null when they cannot be worked out (no income, or fewer than two
     * months to compare).
     */
    public record InsightsVm(Double savingsRatePercent, Double incomeChangePercent, Double expenseChangePercent,
            Double netChangePercent) {
    }

    /** One month: its label and its income, expense (negative) and net. */
    public record MonthVm(java.time.YearMonth month, String label, double income, double expense, double net) {
    }

    /** One day: income and the magnitude of the expense (both zero or more). */
    public record DayVm(LocalDate date, double income, double expense) {
    }

    /** The cumulative net of one account, one point per month (dated on the last day of the month). */
    public record PositionVm(String accountLabel, List<PointVm> points) {

        public PositionVm {
            points = List.copyOf(points);
        }
    }

    /** One point of a position line. */
    public record PointVm(LocalDate date, double value) {
    }

    /** A row of a top list. */
    public record RankedVm(java.util.UUID movementId, java.util.UUID accountId, LocalDate date, String dateText,
            String accountLabel, String description, BigDecimal amount) {
    }

    /** A row of the volume by kind table. */
    public record KindVm(io.github.gerarc.arqueo.domain.analytics.model.FlowKind kind, String kindLabel, int count,
            BigDecimal volume) {
    }
}
