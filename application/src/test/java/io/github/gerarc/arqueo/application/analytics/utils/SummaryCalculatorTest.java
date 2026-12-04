package io.github.gerarc.arqueo.application.analytics.utils;

import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryReport;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class SummaryCalculatorTest {

    private static final Currency COP = Currency.getInstance("COP");
    private static final SummaryQuery QUERY = new SummaryQuery(COP,
            new DateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31)));
    private static final UUID ACCOUNT = UUID.fromString("00000000-0000-0000-0000-000000000007");

    private static FlowRow row(String date, String amount, TransactionType type) {
        return new FlowRow(UUID.randomUUID(), ACCOUNT, LocalDate.parse(date), Money.of(amount, "COP"), type, false,
                "synthetic");
    }

    @Test
    void internalAndInvestmentMovementsLeaveIncomeAndExpenseAndTopOutflowsAreOrdered() {
        SummaryReport report = SummaryCalculator.calculate(QUERY, List.of(
                row("2025-02-01", "500", TransactionType.PAYROLL_INCOME),
                row("2025-02-02", "-40", TransactionType.PURCHASE),
                row("2025-02-03", "-100", TransactionType.PURCHASE),
                row("2025-02-04", "-999", TransactionType.CARD_PAYMENT),
                row("2025-02-05", "-300", TransactionType.FUND_DEPOSIT)));

        assertThat(report.totals().income().amount()).isEqualByComparingTo("500");
        assertThat(report.totals().expense().amount()).isEqualByComparingTo("-140");
        assertThat(report.totals().net().amount()).isEqualByComparingTo("360");
        assertThat(report.internalCount()).isEqualTo(1);
        assertThat(report.topOutflows()).hasSize(2);
        assertThat(report.topOutflows().getFirst().amount().amount()).isEqualByComparingTo("-100");
    }
}
