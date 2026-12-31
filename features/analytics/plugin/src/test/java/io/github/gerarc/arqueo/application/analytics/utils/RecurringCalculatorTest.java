package io.github.gerarc.arqueo.application.analytics.utils;

import io.github.gerarc.arqueo.application.analytics.utils.constants.RecurringCalculatorConstants;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.RecurringPayment;
import io.github.gerarc.arqueo.domain.analytics.model.RecurringReport;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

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
    void aFixedAmountAmongOtherTransfersOfTheSameDescriptionIsRecurring() {
        RecurringReport report = RecurringCalculator.calculate(QUERY, List.of(
                row("2025-01-05", "-700", "BANK TRANSFER"), row("2025-01-09", "-35", "BANK TRANSFER"),
                row("2025-01-11", "-120", "BANK TRANSFER"), row("2025-02-04", "-700", "BANK TRANSFER"),
                row("2025-02-06", "-35", "BANK TRANSFER"), row("2025-02-08", "-35", "BANK TRANSFER"),
                row("2025-03-06", "-700", "BANK TRANSFER"), row("2025-03-21", "-18", "BANK TRANSFER")), cop("0"));

        assertThat(report.payments()).singleElement().satisfies(payment -> {
            assertThat(payment.average().amount()).isEqualByComparingTo("-700");
            assertThat(payment.occurrences()).isEqualTo(3);
            assertThat(payment.cadenceDays()).isEqualTo(30);
        });
    }

    @Test
    void aCategoryOfItsOwnKeepsASeriesTogetherWhenItsAmountChanges() {
        UUID rent = UUID.fromString("00000000-0000-0000-0000-0000000000aa");
        RecurringReport report = RecurringCalculator.calculate(QUERY, List.of(
                categorised("2025-01-05", "-700", rent), row("2025-01-09", "-35", "BANK TRANSFER"),
                categorised("2025-02-04", "-700", rent), row("2025-02-06", "-35", "BANK TRANSFER"),
                categorised("2025-03-06", "-750", rent)), cop("0"));

        assertThat(report.payments()).singleElement().satisfies(payment -> {
            assertThat(payment.categoryId()).contains(rent);
            assertThat(payment.occurrences()).isEqualTo(3);
        });
    }

    private static FlowRow categorised(String date, String amount, UUID category) {
        return new FlowRow(UUID.randomUUID(), ACCOUNT, LocalDate.parse(date), new Money(new BigDecimal(amount), COP),
                TransactionType.UNCLASSIFIED, false, "BANK TRANSFER", java.util.Optional.of(category));
    }

    @Test
    void twoOccurrencesAreNeverRecurringEvenOnAStandardCadence() {
        RecurringReport report = RecurringCalculator.calculate(QUERY, List.of(
                row("2025-01-05", "-100", "LOAN TERM EXTENSION"), row("2025-02-04", "-100", "LOAN TERM EXTENSION")),
                cop("0"));

        assertThat(report.payments()).isEmpty();
    }

    @Test
    void severalPurchasesOnConsecutiveDaysAreOneVisitOfAWeeklyHabit() {
        List<FlowRow> rows = new java.util.ArrayList<>();
        LocalDate friday = LocalDate.of(2025, 1, 3);
        for (int week = 0; week < 10; week++) {
            rows.add(row(friday.plusWeeks(week).toString(), "-10", "CORNER SHOP"));
            rows.add(row(friday.plusWeeks(week).toString(), "-5", "CORNER SHOP"));
            if (week % 2 == 0) {
                rows.add(row(friday.plusWeeks(week).plusDays(1).toString(), "-5", "CORNER SHOP"));
            }
        }

        RecurringReport report = RecurringCalculator.calculate(QUERY, rows, cop("0"));

        assertThat(report.payments()).singleElement().satisfies(payment -> {
            assertThat(payment.occurrences()).isEqualTo(10);
            assertThat(payment.cadenceDays()).isEqualTo(7);
        });
    }

    @Test
    void threeIrregularVisitsAreNotRecurring() {
        RecurringReport report = RecurringCalculator.calculate(QUERY, List.of(
                row("2025-01-05", "-40", "CORNER SHOP"), row("2025-01-12", "-45", "CORNER SHOP"),
                row("2025-04-20", "-30", "CORNER SHOP")), cop("0"));

        assertThat(report.payments()).isEmpty();
    }

    @Test
    void anExtraPaymentBetweenRegularOnesDoesNotHideAFortnightlyPayroll() {
        // Fortnightly payments with two off-rhythm gaps (an extra payment and its correction).
        String[] dates = {"2025-01-15", "2025-01-30", "2025-02-14", "2025-03-01", "2025-03-15", "2025-03-30",
                "2025-04-14", "2025-04-25", "2025-04-30", "2025-05-15", "2025-05-30", "2025-06-14"};
        List<FlowRow> rows = new java.util.ArrayList<>();
        for (String date : dates) {
            rows.add(row(date, "500", "PAYROLL EXAMPLE"));
        }

        assertThat(RecurringCalculator.calculate(QUERY, rows, cop("0")).payments()).singleElement()
                .satisfies(payment -> assertThat(payment.cadenceDays()).isEqualTo(15));
    }

    @Test
    void aMissingStatementDoesNotBendTheCadence() {
        // The April charge is missing (statement not imported): the gap of two months keeps the monthly rhythm.
        RecurringReport report = RecurringCalculator.calculate(QUERY, List.of(
                row("2025-01-05", "-100", "GYM"), row("2025-02-04", "-100", "GYM"),
                row("2025-03-06", "-100", "GYM"), row("2025-05-05", "-100", "GYM")), cop("0"));

        assertThat(report.payments()).singleElement()
                .satisfies(payment -> assertThat(payment.cadenceDays()).isEqualTo(30));
    }

    @Test
    void cardRefundsAreNeverRecurringIncome() {
        FlowRow refund1 = new FlowRow(UUID.randomUUID(), ACCOUNT, LocalDate.parse("2025-01-05"), cop("2"),
                TransactionType.CARD_REFUND, false, "STREAMING");
        FlowRow refund2 = new FlowRow(UUID.randomUUID(), ACCOUNT, LocalDate.parse("2025-02-04"), cop("2"),
                TransactionType.CARD_REFUND, false, "STREAMING");
        FlowRow refund3 = new FlowRow(UUID.randomUUID(), ACCOUNT, LocalDate.parse("2025-03-06"), cop("2"),
                TransactionType.CARD_REFUND, false, "STREAMING");

        assertThat(RecurringCalculator.calculate(QUERY, List.of(refund1, refund2, refund3), cop("0")).payments())
                .isEmpty();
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
                row("2025-01-05", "-100", "RENT"), row("2025-02-04", "-100", "RENT"),
                row("2025-03-06", "-100", "RENT")), cop("1000"));

        // Cadence 30 days, last on 2025-03-06: it comes back every 30 days, twelve times in the 360 days of the projection.
        assertThat(report.projection()).hasSize(RecurringCalculatorConstants.PROJECTION_DAYS);
        assertThat(report.projection().getLast().balance().amount()).isEqualByComparingTo("-200");
        assertThat(report.projection().getFirst().balance().amount()).isEqualByComparingTo("1000");
    }

    @Test
    void aPayrollWithTwoMonthsMissingIsStillRecurring() {
        RecurringReport report = RecurringCalculator.calculate(QUERY, List.of(
                row("2025-01-15", "1000", "PAYROLL A"), row("2025-01-30", "1000", "PAYROLL A"),
                row("2025-02-14", "1000", "PAYROLL A"), row("2025-02-28", "1000", "PAYROLL A"),
                row("2025-04-30", "-1", "LAST SHOP")), cop("0"));

        assertThat(report.payments()).extracting(RecurringPayment::description).containsExactly("PAYROLL A");
    }

    @Test
    void aMovementThatStoppedMonthsAgoIsNotRecurringAnymore() {
        RecurringReport report = RecurringCalculator.calculate(QUERY, List.of(
                row("2025-01-10", "-5", "OLD GYM"), row("2025-02-09", "-5", "OLD GYM"),
                row("2025-03-11", "-5", "OLD GYM"), row("2026-03-01", "-1", "LAST SHOP")), cop("0"));

        assertThat(report.payments()).isEmpty();
    }
}
