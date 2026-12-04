package io.github.gerarc.arqueo.application.movement.utils;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.model.BalanceHistory;
import io.github.gerarc.arqueo.domain.movement.model.BalancePoint;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class BalanceHistoryCalculatorTest {

    private static final Account SAVINGS =
            Account.identify(new Institution("example-bank"), AccountKind.SAVINGS, "900011112222");
    private static final Account CARD =
            Account.identify(new Institution("example-card"), AccountKind.CREDIT_CARD, "900033334444");
    private static final UUID SAVINGS_ID = FactIds.account(SAVINGS);

    private static LocalDate d(int day) {
        return LocalDate.of(2025, 1, day);
    }

    private static StatementOverview statement(Account account, LocalDate from, LocalDate to, String sha,
            String opening, String closing) {
        UUID documentId = FactIds.document(sha);
        return new StatementOverview(FactIds.statement(documentId, 1), documentId, sha, "example-parser",
                account, new StatementPeriod(from, to),
                Optional.of(new SourcedMoney(Money.of(opening, "COP"), new SourceRef(sha, 1, 1))),
                new SourcedMoney(Money.of(closing, "COP"), new SourceRef(sha, 1, 2)),
                ReconciliationStatus.RECONCILED);
    }

    private static StatementLine line(StatementOverview statement, int row, LocalDate date, String amount,
            String balanceAfter) {
        return new StatementLine(statement.statementId(), statement.documentId(), statement.sha256(),
                statement.period().from(), row, FactIds.movement(SAVINGS_ID, "m" + row), statement.accountId(),
                date, Money.of(amount, "COP"), "Movement " + row,
                balanceAfter == null ? Optional.empty() : Optional.of(Money.of(balanceAfter, "COP")),
                new SourceRef(statement.sha256(), 1, row));
    }

    private static StatementLine withoutBalance(StatementOverview statement, int row, LocalDate date, String amount) {
        return line(statement, row, date, amount, null);
    }

    private static BalanceHistory history(DateRange range, List<StatementOverview> statements,
            List<StatementLine> lines) {
        return history(COP, range, statements, lines);
    }

    private static BalanceHistory history(Currency currency, DateRange range, List<StatementOverview> statements,
            List<StatementLine> lines) {
        return BalanceHistoryCalculator.calculate(SAVINGS_ID, currency, range, statements, lines);
    }

    /** A statement in the given currency (its amounts and balances are invented). */
    private static StatementOverview statementIn(String currency, Account account, LocalDate from, LocalDate to,
            String sha, String opening, String closing) {
        UUID documentId = FactIds.document(sha);
        return new StatementOverview(FactIds.statement(documentId, 1), documentId, sha, "example-parser",
                account, new StatementPeriod(from, to),
                Optional.of(new SourcedMoney(Money.of(opening, currency), new SourceRef(sha, 1, 1))),
                new SourcedMoney(Money.of(closing, currency), new SourceRef(sha, 1, 2)),
                ReconciliationStatus.RECONCILED);
    }

    /** A movement of a statement, in the currency of that statement. */
    private static StatementLine lineIn(StatementOverview statement, int row, LocalDate date, String amount,
            String balanceAfter) {
        String currency = statement.currency().getCurrencyCode();
        return new StatementLine(statement.statementId(), statement.documentId(), statement.sha256(),
                statement.period().from(), row, FactIds.movement(SAVINGS_ID, currency + row), statement.accountId(),
                date, Money.of(amount, currency), "Movement " + row,
                balanceAfter == null ? Optional.empty() : Optional.of(Money.of(balanceAfter, currency)),
                new SourceRef(statement.sha256(), 1, row));
    }

    /** One line per point: the date and the balance amount, for readable assertions. */
    private static List<String> summary(BalanceHistory history) {
        return history.points().stream()
                .map(point -> point.date() + " " + point.balance().amount().toPlainString())
                .toList();
    }

    private static final DateRange WHOLE_JANUARY = new DateRange(d(1), d(31));

    @Test
    void rowBalancesAreUsedWhenThePrintedStatementGivesThem() {
        StatementOverview statement = statement(SAVINGS, d(1), d(31), "1".repeat(64), "100.00", "130.00");
        List<StatementLine> lines = List.of(
                line(statement, 1, d(5), "-20.00", "80.00"),
                line(statement, 2, d(10), "50.00", "130.00"));

        assertThat(summary(history(WHOLE_JANUARY, List.of(statement), lines))).containsExactly(
                "2025-01-01 100.00", "2025-01-05 80.00", "2025-01-10 130.00", "2025-01-31 130.00");
    }

    @Test
    void withoutRowBalancesRowsListedOutOfDateOrderStillGiveTheBalanceOfEachDay() {
        // A card lists the later purchase first: the balance of the 10th must not include the one of the 20th.
        StatementOverview statement = statement(SAVINGS, d(1), d(31), "3".repeat(64), "100.00", "50.00");
        List<StatementLine> lines = List.of(
                withoutBalance(statement, 1, d(20), "-20.00"),
                withoutBalance(statement, 2, d(10), "-30.00"));

        assertThat(summary(history(WHOLE_JANUARY, List.of(statement), lines))).containsExactly(
                "2025-01-01 100.00", "2025-01-10 70.00", "2025-01-20 50.00", "2025-01-31 50.00");
    }

    @Test
    void withoutRowBalancesTheBalanceIsOpeningPlusTheCumulativeSignedAmounts() {
        StatementOverview statement = statement(SAVINGS, d(1), d(31), "2".repeat(64), "100.00", "130.00");
        List<StatementLine> lines = List.of(
                withoutBalance(statement, 1, d(5), "-20.00"),
                withoutBalance(statement, 2, d(10), "50.00"));

        assertThat(summary(history(WHOLE_JANUARY, List.of(statement), lines))).containsExactly(
                "2025-01-01 100.00", "2025-01-05 80.00", "2025-01-10 130.00", "2025-01-31 130.00");
    }

    @Test
    void theClosingBalanceOfTheStatementIsTheLastPointOfItsPeriod() {
        StatementOverview statement = statement(SAVINGS, d(1), d(31), "3".repeat(64), "100.00", "999.00");

        assertThat(summary(history(WHOLE_JANUARY, List.of(statement), List.of())))
                .containsExactly("2025-01-01 100.00", "2025-01-31 999.00");
    }

    @Test
    void whenStatementsOverlapTheEarliestStatementWinsForTheDatesItCovers() {
        StatementOverview first = statement(SAVINGS, d(1), d(31), "4".repeat(64), "100.00", "150.00");
        // Its opening balance is deliberately wrong: the earlier statement must win for 2025-01-15 to 2025-01-31.
        StatementOverview second = statement(SAVINGS, d(15), LocalDate.of(2025, 2, 15), "5".repeat(64), "999.00", "200.00");

        assertThat(summary(history(new DateRange(d(1), LocalDate.of(2025, 2, 28)), List.of(first, second), List.of())))
                .containsExactly("2025-01-01 100.00", "2025-01-31 150.00", "2025-02-15 200.00");
    }

    @Test
    void aGapBetweenStatementsIsNotFilledWithInventedPoints() {
        StatementOverview first = statement(SAVINGS, d(1), d(10), "6".repeat(64), "100.00", "120.00");
        StatementOverview second = statement(SAVINGS, d(20), d(31), "7".repeat(64), "120.00", "140.00");

        assertThat(summary(history(WHOLE_JANUARY, List.of(first, second), List.of()))).containsExactly(
                "2025-01-01 100.00", "2025-01-10 120.00", "2025-01-20 120.00", "2025-01-31 140.00");
    }

    @Test
    void theHistoryIsClippedToTheRequestedRangeWithACarryInPointAtItsStart() {
        StatementOverview statement = statement(SAVINGS, d(1), d(31), "8".repeat(64), "100.00", "140.00");
        List<StatementLine> lines = List.of(line(statement, 1, d(10), "30.00", "130.00"));

        assertThat(summary(history(new DateRange(d(5), d(15)), List.of(statement), lines))).containsExactly(
                "2025-01-05 100.00", "2025-01-10 130.00");
    }

    @Test
    void theLastValueOfADayWins() {
        StatementOverview statement = statement(SAVINGS, d(1), d(31), "9".repeat(64), "100.00", "90.00");
        List<StatementLine> lines = List.of(
                line(statement, 2, d(10), "-10.00", "90.00"),
                line(statement, 1, d(10), "10.00", "110.00"));

        assertThat(summary(history(WHOLE_JANUARY, List.of(statement), lines))).containsExactly(
                "2025-01-01 100.00", "2025-01-10 90.00", "2025-01-31 90.00");
    }

    @Test
    void pointsAreSortedByDateWhateverTheOrderOfTheLines() {
        StatementOverview statement = statement(SAVINGS, d(1), d(31), "a".repeat(64), "100.00", "100.00");
        List<StatementLine> lines = List.of(
                line(statement, 1, d(20), "1.00", "101.00"),
                line(statement, 2, d(5), "1.00", "102.00"));

        List<LocalDate> dates = history(WHOLE_JANUARY, List.of(statement), lines).points().stream()
                .map(BalancePoint::date).toList();

        assertThat(dates).isSorted();
        assertThat(dates).containsExactly(d(1), d(5), d(20), d(31));
    }

    @Test
    void statementsOfOtherAccountsAreIgnored() {
        StatementOverview other = statement(CARD, d(1), d(31), "b".repeat(64), "5.00", "6.00");

        BalanceHistory history = history(WHOLE_JANUARY, List.of(other), List.of());

        assertThat(history.accountId()).isEqualTo(SAVINGS_ID);
        assertThat(history.points()).isEmpty();
    }

    // ------------------------------------------------------------------ one ledger per currency

    private static final Currency COP = Currency.getInstance("COP");
    private static final Currency USD = Currency.getInstance("USD");

    @Test
    void theHistoryReportsTheCurrencyItWasBuiltFor() {
        BalanceHistory history = history(USD, WHOLE_JANUARY, List.of(), List.of());

        assertThat(history.currency()).isEqualTo(USD);
        assertThat(history.points()).isEmpty();
    }

    @Test
    void aCurrencyLedgerIgnoresTheStatementsAndLinesOfTheOtherCurrency() {
        StatementOverview pesos = statementIn("COP", SAVINGS, d(1), d(31), "c".repeat(64), "100.00", "70.00");
        StatementOverview dollars = statementIn("USD", SAVINGS, d(1), d(31), "d".repeat(64), "50.00", "45.00");
        List<StatementLine> lines = List.of(
                lineIn(pesos, 1, d(5), "-30.00", "70.00"),
                lineIn(dollars, 1, d(10), "-5.00", "45.00"));
        List<StatementOverview> statements = List.of(pesos, dollars);

        BalanceHistory pesosHistory = history(COP, WHOLE_JANUARY, statements, lines);
        BalanceHistory dollarsHistory = history(USD, WHOLE_JANUARY, statements, lines);

        assertThat(summary(pesosHistory)).containsExactly("2025-01-01 100.00", "2025-01-05 70.00",
                "2025-01-31 70.00");
        assertThat(summary(dollarsHistory)).containsExactly("2025-01-01 50.00", "2025-01-10 45.00",
                "2025-01-31 45.00");
        assertThat(dollarsHistory.points()).allSatisfy(point ->
                assertThat(point.balance().currency()).isEqualTo(USD));
    }

    @Test
    void aDollarLedgerWithoutBalancesInItsRowsUsesItsOwnRunningAmounts() {
        StatementOverview dollars = statementIn("USD", SAVINGS, d(1), d(31), "e".repeat(64), "10.00", "7.00");
        List<StatementLine> lines = List.of(lineIn(dollars, 1, d(4), "-3.00", null));

        BalanceHistory history = history(USD, WHOLE_JANUARY, List.of(dollars), lines);

        assertThat(summary(history)).containsExactly("2025-01-01 10.00", "2025-01-04 7.00", "2025-01-31 7.00");
    }

    @Test
    void aCurrencyWithoutStatementsInTheAccountGivesNoPoints() {
        StatementOverview pesos = statementIn("COP", SAVINGS, d(1), d(31), "f".repeat(64), "100.00", "70.00");

        BalanceHistory history = history(USD, WHOLE_JANUARY, List.of(pesos), List.of());

        assertThat(history.points()).isEmpty();
    }
}
