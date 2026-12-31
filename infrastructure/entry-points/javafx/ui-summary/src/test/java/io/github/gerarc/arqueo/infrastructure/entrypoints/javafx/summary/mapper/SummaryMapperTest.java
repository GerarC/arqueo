package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.mapper;

import io.github.gerarc.arqueo.domain.analytics.model.FlowTotals;
import io.github.gerarc.arqueo.domain.analytics.model.MonthlyFlow;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryReport;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.InsightsVm;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/** Invented amounts only. */
class SummaryMapperTest {

    private static final Currency COP = Currency.getInstance("COP");
    private static final SummaryMapper MAPPER = new SummaryMapper(new Messages(SupportedLanguage.ENGLISH),
            new DisplayFormats(Locale.US), id -> Optional.empty());

    private static FlowTotals totals(String income, String expense) {
        Money in = Money.of(income, "COP");
        Money out = Money.of(expense, "COP");
        return new FlowTotals(in, out, in.plus(out));
    }

    private static SummaryReport report(FlowTotals now, List<MonthlyFlow> months) {
        return new SummaryReport(COP, new DateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31)), now,
                months, List.of(), List.of(), List.of(), List.of(), List.of(), 0);
    }

    @Test
    void insightsCarryTheSavingsRateAndTheLastTwoMonths() {
        // Savings rate 600 / 1000; both months are complete, so February is compared with January.
        List<MonthlyFlow> months = List.of(
                new MonthlyFlow(YearMonth.of(2025, 1), totals("800", "-300")),
                new MonthlyFlow(YearMonth.of(2025, 2), totals("1000", "-400")));

        InsightsVm insights = MAPPER.map(report(totals("1000", "-400"), months)).insights();

        assertThat(insights.savingsRatePercent()).isCloseTo(60.0, org.assertj.core.data.Offset.offset(0.01));
        assertThat(insights.change().income()).isGreaterThan(insights.change().previousIncome());
        assertThat(insights.change().expense()).isPositive();
    }

    @Test
    void insightsAreNullWhenTheyCannotBeWorkedOut() {
        // No income, and only one month: no savings rate and no change to compare.
        List<MonthlyFlow> months = List.of(new MonthlyFlow(YearMonth.of(2025, 1), totals("0", "-50")));

        InsightsVm insights = MAPPER.map(report(totals("0", "-50"), months)).insights();

        assertThat(insights.savingsRatePercent()).isNull();
        assertThat(insights.change()).isNull();
    }
}
