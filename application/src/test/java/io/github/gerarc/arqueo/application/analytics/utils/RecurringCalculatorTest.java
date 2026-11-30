package io.github.gerarc.arqueo.application.analytics.utils;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.application.analytics.utils.constants.RecurringCalculatorConstants;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.RecurringReport;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class RecurringCalculatorTest {

    private static final Currency COP = Currency.getInstance("COP");
    private static final UUID ACCOUNT = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final SummaryQuery QUERY = new SummaryQuery(COP,
            new DateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31)));

    private static FlowRow row(String date, String amount, String description) {
        return new FlowRow(UUID.randomUUID(), ACCOUNT, LocalDate.parse(date), new Money(new BigDecimal(amount), COP),
                TransactionType.UNCLASSIFIED, false, description);
    }

    private static Money cop(String amount) {
        return new Money(new BigDecimal(amount), COP);
    }

    @Test
    void findsMovementsThatComeBackAndIgnoresDigitsInTheDescription() {
        RecurringReport report = RecurringCalculator.calculate(QUERY, List.of(
                row("2025-01-05", "-100", "STREAMING PLAN 0105"),
                row("2025-02-04", "-100", "STREAMING PLAN 0204"),
                row("2025-03-06", "-100", "STREAMING PLAN 0306"),
                row("2025-02-10", "-40", "ONE OFF SHOP")), cop("0"));

        assertThat(report.payments()).singleElement().satisfies(payment -> {
            assertThat(payment.occurrences()).isEqualTo(3);
            assertThat(payment.average().amount()).isEqualByComparingTo("-100");
            assertThat(payment.cadenceDays()).isEqualTo(30);
        });
        assertThat(report.asOf()).isEqualTo(LocalDate.of(2025, 3, 6));
    }

    @Test
    void keepsIncomeAndExpenseWithTheSameTextApart() {
        RecurringReport report = RecurringCalculator.calculate(QUERY, List.of(
                row("2025-01-05", "-100", "TRANSFER"), row("2025-02-05", "100", "TRANSFER")), cop("0"));

        assertThat(report.payments()).isEmpty();
    }

    @Test
    void projectsTheNextOccurrencesFromTheStartingBalance() {
        RecurringReport report = RecurringCalculator.calculate(QUERY, List.of(
                row("2025-01-05", "-100", "RENT"), row("2025-02-04", "-100", "RENT")), cop("1000"));

        // Cadence 30 days, last on 2025-02-04, 90 days end on 2025-05-05: it comes back on 03-06, 04-05 and 05-05.
        assertThat(report.projection()).hasSize(RecurringCalculatorConstants.PROJECTION_DAYS);
        assertThat(report.projection().getLast().balance().amount()).isEqualByComparingTo("700");
        assertThat(report.projection().getFirst().balance().amount()).isEqualByComparingTo("1000");
    }
}
