package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Currency;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SummaryReportInsightsTest {

    private static final Currency COP = Currency.getInstance("COP");

    private static Money cop(String amount) {
        return Money.of(amount, "COP");
    }

    private static FlowTotals totals(String income, String expense) {
        Money in = cop(income);
        Money out = cop(expense);
        return new FlowTotals(in, out, in.plus(out));
    }

    private static MonthlyFlow month(int month, String income, String expense) {
        return new MonthlyFlow(YearMonth.of(2025, month), totals(income, expense));
    }

    private static SummaryReport report(FlowTotals total, List<MonthlyFlow> months) {
        return new SummaryReport(COP, new DateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31)), total,
                months, List.of(), List.of(), List.of(), List.of(), List.of(), 0);
    }

    @Test
    void savingsRateIsTheNetShareOfTheIncome() {
        SummaryReport report = report(totals("1000", "-250"), List.of());

        assertThat(report.savingsRate()).hasValueSatisfying(rate -> assertThat(rate).isEqualByComparingTo("0.75"));
    }

    @Test
    void savingsRateIsEmptyWithoutIncome() {
        assertThat(report(totals("0", "-250"), List.of()).savingsRate()).isEmpty();
    }

    @Test
    void changesCompareTheLastMonthWithTheOneBefore() {
        SummaryReport report = report(totals("2200", "-1100"),
                List.of(month(1, "1000", "-500"), month(2, "1200", "-600")));

        assertThat(report.incomeChange()).hasValueSatisfying(change -> assertThat(change).isEqualByComparingTo("0.2"));
        // Spending went from 500 to 600: it grew by a fifth even though both figures are negative.
        assertThat(report.expenseChange()).hasValueSatisfying(change -> assertThat(change).isEqualByComparingTo("0.2"));
        assertThat(report.netChange()).hasValueSatisfying(change -> assertThat(change).isEqualByComparingTo("0.2"));
    }

    @Test
    void changesAreEmptyWithOneMonthOrAZeroPreviousMonth() {
        assertThat(report(totals("1000", "-500"), List.of(month(1, "1000", "-500"))).incomeChange()).isEmpty();
        assertThat(report(totals("1000", "0"), List.of(month(1, "0", "0"), month(2, "1000", "0"))).incomeChange())
                .isEmpty();
    }
}
