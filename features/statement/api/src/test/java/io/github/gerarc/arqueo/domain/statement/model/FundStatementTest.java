package io.github.gerarc.arqueo.domain.statement.model;

import java.util.List;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedDecimal;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Invented data: a made-up fund, account digits and amounts. */
class FundStatementTest {

    private static final String SHA = "f".repeat(64);
    private static final Account FUND_ACCOUNT = Account.identify(
            new Institution("example-fund"), AccountKind.INVESTMENT_FUND, "900055556666");
    private static final StatementPeriod MARCH =
            new StatementPeriod(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31));
    private static final SourceRef CLOSING_SOURCE = new SourceRef(SHA, 1, 20);

    private static Money cop(String amount) {
        return Money.of(amount, "COP");
    }

    private static SourcedDecimal decimal(String value, int line) {
        return new SourcedDecimal(new BigDecimal(value), new SourceRef(SHA, 1, line));
    }

    private static Map<FundFigure, SourcedMoney> allFigures() {
        Map<FundFigure, SourcedMoney> figures = new EnumMap<>(FundFigure.class);
        figures.put(FundFigure.ADDITIONS, new SourcedMoney(cop("50000.00"), new SourceRef(SHA, 1, 10)));
        figures.put(FundFigure.WITHDRAWALS, new SourcedMoney(cop("-20000.00"), new SourceRef(SHA, 1, 11)));
        figures.put(FundFigure.NET_YIELD, new SourcedMoney(cop("1250.00"), new SourceRef(SHA, 1, 12)));
        figures.put(FundFigure.WITHHOLDING, new SourcedMoney(cop("-40.00"), new SourceRef(SHA, 1, 13)));
        return figures;
    }

    /** A statement with the given figures, units and movements; the rest is valid. */
    private static FundStatement statement(Map<FundFigure, SourcedMoney> figures, List<Transaction> transactions,
            SourcedDecimal openingUnits, SourcedDecimal closingUnits, SourcedDecimal unitValue) {
        return new FundStatement(SHA, FUND_ACCOUNT, MARCH,
                new SourcedMoney(cop("100000.00"), new SourceRef(SHA, 1, 4)),
                new SourcedMoney(cop("131250.00"), CLOSING_SOURCE),
                openingUnits, closingUnits, unitValue, figures,
                Optional.of(decimal("1.25", 21)), Optional.of(decimal("0.10", 22)), transactions, ReconciliationStatus.RECONCILED);
    }

    private static FundStatement statementWithUnits(SourcedDecimal openingUnits, SourcedDecimal closingUnits,
            SourcedDecimal unitValue) {
        return statement(allFigures(), List.of(), openingUnits, closingUnits, unitValue);
    }

    private static FundStatement valid() {
        return statementWithUnits(decimal("1000.00", 6), decimal("1050.00", 7), decimal("125.00", 8));
    }

    private static Transaction deposit(String amount, int line) {
        return new Transaction(LocalDate.of(2026, 3, 5), cop(amount), "Aporte Ejemplo",
                TransactionType.UNCLASSIFIED, Optional.empty(), Optional.empty(), new SourceRef(SHA, 2, line));
    }

    @Test
    void aStatementWithTheFourFiguresKeepsItsUnitsValueAndPercentages() {
        FundStatement fund = valid();

        assertThat(fund.institution()).isEqualTo(new Institution("example-fund"));
        assertThat(fund.account()).isEqualTo(FUND_ACCOUNT);
        assertThat(fund.closingBalance().money()).isEqualTo(cop("131250.00"));
        assertThat(fund.closingUnits().value()).isEqualByComparingTo("1050.00");
        assertThat(fund.unitValue().value()).isEqualByComparingTo("125.00");
        assertThat(fund.netReturnPercent().orElseThrow().value()).isEqualByComparingTo("1.25");
        assertThat(fund.figures()).containsOnlyKeys(FundFigure.values());
    }

    @Test
    void aStatementWithoutAdditionsOrWithdrawalsIsRefusedAndNamesTheMissingOne() {
        for (FundFigure missing : List.of(FundFigure.ADDITIONS, FundFigure.WITHDRAWALS)) {
            Map<FundFigure, SourcedMoney> figures = allFigures();
            figures.remove(missing);

            assertThatThrownBy(() -> statement(figures, List.of(), decimal("1000.00", 6),
                    decimal("1050.00", 7), decimal("125.00", 8)))
                    .as("without %s", missing)
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("needs the figure " + missing);
        }
    }

    @Test
    void aFigureInAnotherCurrencyIsRefused() {
        Map<FundFigure, SourcedMoney> figures = allFigures();
        figures.put(FundFigure.NET_YIELD, new SourcedMoney(Money.of("12.50", "USD"), CLOSING_SOURCE));

        assertThatThrownBy(() -> statement(figures, List.of(), decimal("1000.00", 6), decimal("1050.00", 7),
                decimal("125.00", 8)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("single currency");
    }

    @Test
    void anOpeningBalanceInAnotherCurrencyIsRefused() {
        assertThatThrownBy(() -> new FundStatement(SHA, FUND_ACCOUNT, MARCH,
                new SourcedMoney(Money.of("1000.00", "USD"), CLOSING_SOURCE),
                new SourcedMoney(cop("131250.00"), CLOSING_SOURCE),
                decimal("1000.00", 6), decimal("1050.00", 7), decimal("125.00", 8), allFigures(),
                Optional.of(decimal("1.25", 21)), Optional.of(decimal("0.10", 22)), List.of(), ReconciliationStatus.RECONCILED))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("single currency");
    }

    @Test
    void aMovementInAnotherCurrencyIsRefused() {
        Transaction dollars = new Transaction(LocalDate.of(2026, 3, 5), Money.of("10.00", "USD"),
                "Aporte Ejemplo Exterior", TransactionType.UNCLASSIFIED, Optional.empty(), Optional.empty(),
                new SourceRef(SHA, 2, 3));

        assertThatThrownBy(() -> statement(allFigures(), List.of(dollars), decimal("1000.00", 6),
                decimal("1050.00", 7), decimal("125.00", 8)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("single currency");
    }

    @Test
    void negativeOpeningUnitsAreRefused() {
        assertThatThrownBy(() -> statementWithUnits(decimal("-1.00", 6), decimal("1050.00", 7),
                decimal("125.00", 8)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be negative");
    }

    @Test
    void negativeClosingUnitsAreRefused() {
        assertThatThrownBy(() -> statementWithUnits(decimal("1000.00", 6), decimal("-0.01", 7),
                decimal("125.00", 8)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be negative");
    }

    @Test
    void aNegativeUnitValueIsRefused() {
        assertThatThrownBy(() -> statementWithUnits(decimal("1000.00", 6), decimal("1050.00", 7),
                decimal("-125.00", 8)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("must not be negative");
    }

    @Test
    void zeroUnitsAndAZeroUnitValueAreAccepted() {
        FundStatement fund = statementWithUnits(decimal("0", 6), decimal("0", 7), decimal("0", 8));

        assertThat(fund.closingUnits().value().signum()).isZero();
        assertThat(fund.unitValue().value().signum()).isZero();
    }

    @Test
    void theFiguresAreCopiedAndCannotBeChangedFromOutside() {
        Map<FundFigure, SourcedMoney> figures = allFigures();
        FundStatement fund = statement(figures, List.of(), decimal("1000.00", 6), decimal("1050.00", 7),
                decimal("125.00", 8));

        figures.remove(FundFigure.ADDITIONS);

        assertThat(fund.figures()).containsOnlyKeys(FundFigure.values());
        assertThatThrownBy(() -> fund.figures().remove(FundFigure.ADDITIONS))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void theTransactionsAreAnImmutableCopy() {
        List<Transaction> movements = new ArrayList<>(List.of(deposit("50000.00", 3)));
        FundStatement fund = statement(allFigures(), movements, decimal("1000.00", 6), decimal("1050.00", 7),
                decimal("125.00", 8));

        movements.add(deposit("1.00", 4));

        assertThat(fund.transactions()).hasSize(1);
        assertThatThrownBy(() -> fund.transactions().add(deposit("1.00", 5)))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void aMissingClosingBalanceIsRefused() {
        assertThatThrownBy(() -> new FundStatement(SHA, FUND_ACCOUNT, MARCH,
                new SourcedMoney(cop("100000.00"), CLOSING_SOURCE), null,
                decimal("1000.00", 6), decimal("1050.00", 7), decimal("125.00", 8), allFigures(),
                Optional.of(decimal("1.25", 21)), Optional.of(decimal("0.10", 22)), List.of(), ReconciliationStatus.RECONCILED))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("closingBalance");
    }
}
