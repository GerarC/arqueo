package io.github.gerarc.arqueo.application.analytics.utils;

import io.github.gerarc.arqueo.domain.analytics.model.BehaviourReport;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class BehaviourCalculatorTest {

    private static final Currency COP = Currency.getInstance("COP");
    private static final UUID ACCOUNT = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final SummaryQuery QUERY = new SummaryQuery(COP,
            new DateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31)));

    private static FlowRow row(String date, String amount, TransactionType type, boolean internal) {
        return new FlowRow(UUID.randomUUID(), ACCOUNT, LocalDate.parse(date), new Money(new java.math.BigDecimal(amount), COP),
                type, internal, "synthetic");
    }

    @Test
    void groupsExpensesByWeekdayAndFortnightAndLeavesOutTheRest() {
        // 2025-01-06 is a Monday, 2025-01-20 is a Monday too.
        BehaviourReport report = BehaviourCalculator.calculate(QUERY, List.of(
                row("2025-01-06", "-100", TransactionType.PURCHASE, false),
                row("2025-01-20", "-50", TransactionType.PURCHASE, false),
                row("2025-01-21", "-30", TransactionType.UNCLASSIFIED, false),
                row("2025-01-07", "-999", TransactionType.INTERNAL_TRANSFER, false),
                row("2025-01-08", "-999", TransactionType.UNCLASSIFIED, true),
                row("2025-01-09", "500", TransactionType.PAYROLL_INCOME, false)));

        assertThat(report.firstFortnight().amount()).isEqualByComparingTo("100");
        assertThat(report.secondFortnight().amount()).isEqualByComparingTo("80");
        assertThat(report.weekdays()).hasSize(7);
        assertThat(report.weekdays().getFirst().day()).isEqualTo(DayOfWeek.MONDAY);
        assertThat(report.weekdays().getFirst().spent().amount()).isEqualByComparingTo("150");
        assertThat(report.weekdays().getFirst().count()).isEqualTo(2);
        assertThat(report.days()).hasSize(3);
    }

    @Test
    void aCardRefundLowersTheSpendingInsteadOfAddingToIt() {
        BehaviourReport report = BehaviourCalculator.calculate(QUERY, List.of(
                row("2025-01-06", "-100", TransactionType.PURCHASE, false),
                row("2025-01-06", "30", TransactionType.CARD_REFUND, false)));

        assertThat(report.firstFortnight().amount()).isEqualByComparingTo("70");
        assertThat(report.weekdays().getFirst().spent().amount()).isEqualByComparingTo("70");
        assertThat(report.weekdays().getFirst().count()).isEqualTo(1);
    }

    @Test
    void reportsEmptyWhenThereAreNoExpenses() {
        BehaviourReport report = BehaviourCalculator.calculate(QUERY,
                List.of(row("2025-01-09", "500", TransactionType.PAYROLL_INCOME, false)));

        assertThat(report.empty()).isTrue();
        assertThat(report.firstFortnight().amount()).isEqualByComparingTo("0");
    }

    @Test
    void addsUpSeveralExpensesOfTheSameDay() {
        BehaviourReport report = BehaviourCalculator.calculate(QUERY, List.of(
                row("2025-02-03", "-10", TransactionType.PURCHASE, false),
                row("2025-02-03", "-15", TransactionType.COMMISSION, false)));

        assertThat(report.days()).singleElement()
                .satisfies(day -> assertThat(day.spent().amount()).isEqualByComparingTo("25"));
    }
}
