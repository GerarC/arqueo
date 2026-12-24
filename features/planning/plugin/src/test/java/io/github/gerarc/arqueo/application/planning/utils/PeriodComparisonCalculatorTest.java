package io.github.gerarc.arqueo.application.planning.utils;

import io.github.gerarc.arqueo.domain.analytics.utils.SummaryCalculator;
import io.github.gerarc.arqueo.domain.profile.utils.ProfileCalculator;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.planning.model.CategoryChange;
import io.github.gerarc.arqueo.domain.planning.model.ComparisonMode;
import io.github.gerarc.arqueo.domain.planning.model.PeriodComparison;
import io.github.gerarc.arqueo.domain.profile.model.FinancialProfile;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Comparison of two periods and the range they are compared with (synthetic figures only). */
class PeriodComparisonCalculatorTest {

    private static final Currency COP = Currency.getInstance("COP");
    private static final UUID ACCOUNT = UUID.fromString("00000000-0000-0000-0000-000000000007");
    private static final UUID FOOD = UUID.fromString("00000000-0000-0000-0000-0000000000a1");
    private static final UUID TRAVEL = UUID.fromString("00000000-0000-0000-0000-0000000000a2");

    private static FlowRow row(String date, String amount, TransactionType type, UUID category, boolean internal) {
        return new FlowRow(UUID.randomUUID(), ACCOUNT, LocalDate.parse(date), Money.of(amount, "COP"), type,
                internal, "synthetic", Optional.ofNullable(category));
    }

    private static FinancialProfile profile(String from, String to, FlowRow... rows) {
        SummaryQuery query = new SummaryQuery(COP, new DateRange(LocalDate.parse(from), LocalDate.parse(to)));
        return ProfileCalculator.calculate(query, SummaryCalculator.calculate(query, List.of(rows)), List.of(rows), List.of());
    }

    @Test
    void reportsTheDifferenceAndTheRatioAgainstTheEarlierPeriod() {
        FinancialProfile now = profile("2031-02-01", "2031-02-28",
                row("2031-02-02", "1000", TransactionType.PAYROLL_INCOME, null, false),
                row("2031-02-03", "-600", TransactionType.PURCHASE, FOOD, false));
        FinancialProfile before = profile("2031-01-01", "2031-01-31",
                row("2031-01-02", "1000", TransactionType.PAYROLL_INCOME, null, false),
                row("2031-01-03", "-400", TransactionType.PURCHASE, FOOD, false));

        PeriodComparison comparison = PeriodComparisonCalculator.compare(now, before);

        assertThat(comparison.spending().difference().amount()).isEqualByComparingTo("200");
        assertThat(comparison.spending().ratio()).get().usingComparator(java.math.BigDecimal::compareTo)
                .isEqualTo(new java.math.BigDecimal("0.5000"));
        assertThat(comparison.income().ratio()).get().usingComparator(java.math.BigDecimal::compareTo)
                .isEqualTo(java.math.BigDecimal.ZERO);
        assertThat(comparison.currentSavingsRate()).isPresent();
    }

    @Test
    void anEarlierPeriodWithoutFiguresGivesNoRatioInsteadOfDividingByZero() {
        FinancialProfile now = profile("2031-02-01", "2031-02-28",
                row("2031-02-03", "-600", TransactionType.PURCHASE, FOOD, false));
        FinancialProfile before = profile("2031-01-01", "2031-01-31");

        PeriodComparison comparison = PeriodComparisonCalculator.compare(now, before);

        assertThat(comparison.spending().difference().amount()).isEqualByComparingTo("600");
        assertThat(comparison.spending().ratio()).isEmpty();
        assertThat(comparison.previousSavingsRate()).isEmpty();
    }

    @Test
    void aCategoryInOnlyOnePeriodHasZeroInTheOtherAndTheBiggestChangeComesFirst() {
        FinancialProfile now = profile("2031-02-01", "2031-02-28",
                row("2031-02-03", "-100", TransactionType.PURCHASE, FOOD, false),
                row("2031-02-04", "-900", TransactionType.PURCHASE, TRAVEL, false));
        FinancialProfile before = profile("2031-01-01", "2031-01-31",
                row("2031-01-03", "-80", TransactionType.PURCHASE, FOOD, false));

        List<CategoryChange> changes = PeriodComparisonCalculator.compare(now, before).spendingByCategory();

        assertThat(changes).extracting(CategoryChange::categoryId).containsExactly(Optional.of(TRAVEL),
                Optional.of(FOOD));
        assertThat(changes.getFirst().spending().previous().amount()).isEqualByComparingTo("0");
        assertThat(changes.getFirst().spending().ratio()).isEmpty();
    }

    @Test
    void internalTransfersAndCardPaymentsDoNotCountAsSpending() {
        FinancialProfile now = profile("2031-02-01", "2031-02-28",
                row("2031-02-03", "-100", TransactionType.PURCHASE, FOOD, false),
                row("2031-02-04", "-5000", TransactionType.INTERNAL_TRANSFER, null, true),
                row("2031-02-05", "-700", TransactionType.CARD_PAYMENT, null, false));

        PeriodComparison comparison = PeriodComparisonCalculator.compare(now, profile("2031-01-01", "2031-01-31"));

        assertThat(comparison.spending().current().amount()).isEqualByComparingTo("100");
    }

    @Test
    void thePreviousPeriodHasTheSameLengthAndEndsTheDayBefore() {
        DateRange range = new DateRange(LocalDate.of(2031, 3, 1), LocalDate.of(2031, 3, 31));

        assertThat(PreviousRange.of(range, ComparisonMode.PREVIOUS_PERIOD))
                .isEqualTo(new DateRange(LocalDate.of(2031, 1, 29), LocalDate.of(2031, 2, 28)));
    }

    @Test
    void theSamePeriodLastYearShiftsBothEnds() {
        DateRange range = new DateRange(LocalDate.of(2032, 2, 1), LocalDate.of(2032, 2, 29));

        assertThat(PreviousRange.of(range, ComparisonMode.SAME_PERIOD_LAST_YEAR))
                .isEqualTo(new DateRange(LocalDate.of(2031, 2, 1), LocalDate.of(2031, 2, 28)));
    }
}
