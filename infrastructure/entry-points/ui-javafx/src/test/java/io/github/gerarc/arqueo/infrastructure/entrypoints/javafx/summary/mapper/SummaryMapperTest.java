package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.analytics.model.FlowTotals;
import io.github.gerarc.arqueo.domain.analytics.model.MonthlyFlow;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryReport;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel.SummaryVm;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.junit.jupiter.api.Test;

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
    void insightsArePercentagesOfTheFractionsTheReportWorksOut() {
        // Savings rate 600 / 1000; income change (1000 - 800) / 800; expense change (400 - 300) / 300; net (600 - 500) / 500.
        List<MonthlyFlow> months = List.of(
                new MonthlyFlow(YearMonth.of(2025, 1), totals("800", "-300")),
                new MonthlyFlow(YearMonth.of(2025, 2), totals("1000", "-400")));

        SummaryVm.InsightsVm insights = MAPPER.map(report(totals("1000", "-400"), months)).insights();

        assertThat(insights.savingsRatePercent()).isCloseTo(60.0, org.assertj.core.data.Offset.offset(0.01));
        assertThat(insights.incomeChangePercent()).isCloseTo(25.0, org.assertj.core.data.Offset.offset(0.01));
        assertThat(insights.expenseChangePercent()).isCloseTo(33.33, org.assertj.core.data.Offset.offset(0.01));
        assertThat(insights.netChangePercent()).isCloseTo(20.0, org.assertj.core.data.Offset.offset(0.01));
    }

    @Test
    void insightsAreNullWhenTheyCannotBeWorkedOut() {
        // No income, and only one month: no savings rate and no change to compare.
        List<MonthlyFlow> months = List.of(new MonthlyFlow(YearMonth.of(2025, 1), totals("0", "-50")));

        SummaryVm.InsightsVm insights = MAPPER.map(report(totals("0", "-50"), months)).insights();

        assertThat(insights.savingsRatePercent()).isNull();
        assertThat(insights.incomeChangePercent()).isNull();
        assertThat(insights.expenseChangePercent()).isNull();
        assertThat(insights.netChangePercent()).isNull();
    }
}
