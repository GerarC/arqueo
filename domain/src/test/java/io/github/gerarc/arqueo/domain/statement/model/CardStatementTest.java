package io.github.gerarc.arqueo.domain.statement.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Invented data: a made-up bank, card digits and amounts. Signs follow ADR 0024 (the user's side). */
class CardStatementTest {

    private static final String SHA = "c".repeat(64);
    private static final Account CARD = Account.identifyByLast4(
            new Institution("example-bank"), AccountKind.CREDIT_CARD, "4321");
    private static final StatementPeriod JANUARY =
            new StatementPeriod(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));
    private static final SourceRef CLOSING_SOURCE = new SourceRef(SHA, 1, 25);
    private static final SourceRef PREVIOUS_SOURCE = new SourceRef(SHA, 1, 7);

    private static Money cop(String amount) {
        return Money.of(amount, "COP");
    }

    private static Transaction purchase(String date, String amount, int line) {
        return new Transaction(LocalDate.parse(date), cop(amount), "Compra Tienda Ejemplo",
                TransactionType.UNCLASSIFIED, Optional.empty(), Optional.empty(), new SourceRef(SHA, 2, line));
    }

    private static CardStatement statement(List<Transaction> transactions, Map<CardFigure, SourcedMoney> figures) {
        return new CardStatement(SHA, CARD, JANUARY, new SourcedMoney(cop("-70000.00"), CLOSING_SOURCE),
                transactions, figures, ReconciliationStatus.RECONCILED);
    }

    @Test
    void openingBalanceIsTheClosingBalanceMinusTheMovementsWhenNoPreviousBalanceIsPrinted() {
        CardStatement card = statement(List.of(
                purchase("2026-01-05", "-50000.00", 3),
                purchase("2026-01-09", "-20000.00", 4)), Map.of());

        // closing -70.000 = opening + (-50.000) + (-20.000), so the opening was 0.
        assertThat(card.openingBalance().money()).isEqualTo(cop("0.00"));
        assertThat(card.openingBalance().source()).isEqualTo(CLOSING_SOURCE);
    }

    @Test
    void openingBalanceCarriesTheSignOfTheDebtWhenTheMovementsWereEarlierThanTheClosing() {
        CardStatement card = statement(List.of(purchase("2026-01-05", "-10000.00", 3)), Map.of());

        // closing -70.000 minus the movement (-10.000) = -60.000: a debt of 60.000 at the start.
        assertThat(card.openingBalance().money()).isEqualTo(cop("-60000.00"));
    }

    @Test
    void aPrintedPreviousBalanceWinsOverTheDerivedOneAndIsNegatedBecauseItIsADebt() {
        Map<CardFigure, SourcedMoney> figures = new EnumMap<>(CardFigure.class);
        figures.put(CardFigure.PREVIOUS_BALANCE, new SourcedMoney(cop("55000.00"), PREVIOUS_SOURCE));
        CardStatement card = statement(List.of(purchase("2026-01-05", "-10000.00", 3)), figures);

        assertThat(card.openingBalance().money()).isEqualTo(cop("-55000.00"));
        assertThat(card.openingBalance().source()).isEqualTo(PREVIOUS_SOURCE);
    }

    @Test
    void aStatementInAMixedCurrencyTransactionIsRejected() {
        Transaction dollars = new Transaction(LocalDate.of(2026, 1, 5), Money.of("-10.00", "USD"),
                "Compra Ejemplo Exterior", TransactionType.UNCLASSIFIED, Optional.empty(), Optional.empty(),
                new SourceRef(SHA, 2, 5));

        assertThatThrownBy(() -> statement(List.of(purchase("2026-01-05", "-10000.00", 3), dollars), Map.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("single currency");
    }

    @Test
    void aStatementWithAFigureInAnotherCurrencyIsRejected() {
        Map<CardFigure, SourcedMoney> figures = new EnumMap<>(CardFigure.class);
        figures.put(CardFigure.NEW_CHARGES, new SourcedMoney(Money.of("10.00", "USD"), CLOSING_SOURCE));

        assertThatThrownBy(() -> statement(List.of(purchase("2026-01-05", "-10000.00", 3)), figures))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void theFiguresAreCopiedAndCannotBeChangedFromOutside() {
        Map<CardFigure, SourcedMoney> figures = new EnumMap<>(CardFigure.class);
        figures.put(CardFigure.INTEREST, new SourcedMoney(cop("0.00"), CLOSING_SOURCE));
        CardStatement card = statement(List.of(), figures);

        figures.put(CardFigure.MANAGEMENT_FEE, new SourcedMoney(cop("9500.00"), CLOSING_SOURCE));

        assertThat(card.figures()).containsOnlyKeys(CardFigure.INTEREST);
        assertThatThrownBy(() -> card.figures().put(CardFigure.MANAGEMENT_FEE, null))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void theTransactionsAreAnImmutableCopy() {
        List<Transaction> movements = new ArrayList<>(List.of(purchase("2026-01-05", "-10000.00", 3)));
        CardStatement card = statement(movements, Map.of());

        movements.add(purchase("2026-01-06", "-1.00", 4));

        assertThat(card.transactions()).hasSize(1);
        assertThatThrownBy(() -> card.transactions().add(purchase("2026-01-07", "-1.00", 5)))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void theInstitutionIsTheOneOfTheCardAccount() {
        CardStatement card = statement(List.of(), Map.of());

        assertThat(card.institution()).isEqualTo(new Institution("example-bank"));
        assertThat(card.account()).isEqualTo(CARD);
    }

    @Test
    void missingPartsAreRefused() {
        assertThatThrownBy(() -> new CardStatement(SHA, null, JANUARY,
                new SourcedMoney(cop("0.00"), CLOSING_SOURCE), List.of(), Map.of(), ReconciliationStatus.RECONCILED))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new CardStatement(SHA, CARD, JANUARY,
                new SourcedMoney(cop("0.00"), CLOSING_SOURCE), List.of(), null, ReconciliationStatus.RECONCILED))
                .isInstanceOf(NullPointerException.class);
    }
}
