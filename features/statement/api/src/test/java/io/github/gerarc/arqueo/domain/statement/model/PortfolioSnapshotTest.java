package io.github.gerarc.arqueo.domain.statement.model;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Invented data: a made-up brokerage, cash digits, positions and amounts. */
class PortfolioSnapshotTest {

    private static final String SHA = "9".repeat(64);
    private static final Account BROKERAGE = Account.identify(
            new Institution("example-broker"), AccountKind.BROKERAGE, "900077778888");
    private static final LocalDate AS_OF = LocalDate.of(2026, 3, 15);
    private static final StatementPeriod MARCH_TO_THE_15TH =
            new StatementPeriod(LocalDate.of(2026, 3, 1), AS_OF);
    private static final SourceRef SOURCE = new SourceRef(SHA, 1, 5);

    private static Money cop(String amount) {
        return Money.of(amount, "COP");
    }

    /** All thirteen figures in pesos; the total is the sum of the assets minus the liabilities. */
    private static Map<PortfolioFigure, SourcedMoney> allFigures() {
        Map<PortfolioFigure, SourcedMoney> figures = new EnumMap<>(PortfolioFigure.class);
        for (PortfolioFigure figure : PortfolioFigure.values()) {
            figures.put(figure, new SourcedMoney(cop("1000.00"), new SourceRef(SHA, 1, figure.ordinal() + 10)));
        }
        figures.put(PortfolioFigure.TOTAL_PORTFOLIO, new SourcedMoney(cop("123450.00"), SOURCE));
        return figures;
    }

    private static PortfolioPosition position(Money value, Optional<Money> unitPrice) {
        return new PortfolioPosition(PositionKind.EQUITY, "EJEMPLO", Optional.of(new java.math.BigDecimal("10")),
                unitPrice, Optional.of(unitPrice.orElse(value)), Optional.of(LocalDate.of(2025, 11, 3)), value, new SourceRef(SHA, 2, 4));
    }

    private static PortfolioSnapshot snapshot(LocalDate period, LocalDate asOf,
            Map<PortfolioFigure, SourcedMoney> figures, List<PortfolioPosition> positions) {
        return new PortfolioSnapshot(SHA, BROKERAGE, new StatementPeriod(period, asOf), asOf, figures, positions,
                ReconciliationStatus.RECONCILED);
    }

    private static PortfolioSnapshot valid() {
        return new PortfolioSnapshot(SHA, BROKERAGE, MARCH_TO_THE_15TH, AS_OF, allFigures(),
                List.of(position(cop("50000.00"), Optional.of(cop("5000.00")))), ReconciliationStatus.RECONCILED);
    }

    @Test
    void aSnapshotWithAllFiguresHasNoMovementsAndItsTotalIsTheClosingBalance() {
        PortfolioSnapshot snapshot = valid();

        assertThat(snapshot.transactions()).isEmpty();
        // The total portfolio (123450) without the collective funds (1000), which are accounts of their own.
        assertThat(snapshot.closingBalance()).isEqualTo(new SourcedMoney(cop("122450.00"), SOURCE));
        assertThat(snapshot.figures().get(PortfolioFigure.TOTAL_PORTFOLIO).money()).isEqualTo(cop("123450.00"));
        assertThat(snapshot.institution()).isEqualTo(new Institution("example-broker"));
        assertThat(snapshot.currency()).isEqualTo(cop("0").currency());
    }

    @Test
    void theFirstDayOfTheMonthOfTheDateIsThePeriodStart() {
        PortfolioSnapshot snapshot = snapshot(LocalDate.of(2026, 3, 1), AS_OF, allFigures(), List.of());

        assertThat(snapshot.period()).isEqualTo(MARCH_TO_THE_15TH);
        assertThat(snapshot.asOf()).isEqualTo(AS_OF);
    }

    @Test
    void aSnapshotWithoutOneOfTheThirteenFiguresIsRefusedAndNamesTheMissingOne() {
        for (PortfolioFigure missing : PortfolioFigure.values()) {
            Map<PortfolioFigure, SourcedMoney> figures = allFigures();
            figures.remove(missing);

            assertThatThrownBy(() -> snapshot(LocalDate.of(2026, 3, 1), AS_OF, figures, List.of()))
                    .as("without %s", missing)
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("needs the figure " + missing);
        }
    }

    @Test
    void aPeriodThatDoesNotEndOnTheDateOfTheSnapshotIsRefused() {
        assertThatThrownBy(() -> new PortfolioSnapshot(SHA, BROKERAGE,
                new StatementPeriod(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 10)), AS_OF, allFigures(),
                List.of(), ReconciliationStatus.RECONCILED))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("its month up to the date");
    }

    @Test
    void aPeriodThatStartsOnAnotherDayThanTheFirstOfTheMonthIsRefused() {
        assertThatThrownBy(() -> new PortfolioSnapshot(SHA, BROKERAGE,
                new StatementPeriod(LocalDate.of(2026, 3, 2), AS_OF), AS_OF, allFigures(),
                List.of(), ReconciliationStatus.RECONCILED))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("its month up to the date");
    }

    @Test
    void aPeriodThatStartsOnTheFirstOfThePreviousMonthIsRefused() {
        assertThatThrownBy(() -> new PortfolioSnapshot(SHA, BROKERAGE,
                new StatementPeriod(LocalDate.of(2026, 2, 1), AS_OF), AS_OF, allFigures(),
                List.of(), ReconciliationStatus.RECONCILED))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("its month up to the date");
    }

    @Test
    void aFigureInAnotherCurrencyIsRefused() {
        Map<PortfolioFigure, SourcedMoney> figures = allFigures();
        figures.put(PortfolioFigure.CASH, new SourcedMoney(Money.of("10.00", "USD"), SOURCE));

        assertThatThrownBy(() -> snapshot(LocalDate.of(2026, 3, 1), AS_OF, figures, List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("single currency");
    }

    @Test
    void aPositionValueInAnotherCurrencyIsRefused() {
        PortfolioPosition dollars = position(Money.of("10.00", "USD"), Optional.empty());

        assertThatThrownBy(() -> snapshot(LocalDate.of(2026, 3, 1), AS_OF, allFigures(), List.of(dollars)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("single currency");
    }

    @Test
    void aUnitPriceInAnotherCurrencyIsRefusedEvenWhenTheValueIsInPesos() {
        PortfolioPosition priced = position(cop("50000.00"), Optional.of(Money.of("5.00", "USD")));

        assertThatThrownBy(() -> snapshot(LocalDate.of(2026, 3, 1), AS_OF, allFigures(), List.of(priced)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("single currency");
    }

    @Test
    void aPositionWithoutItsOptionalDetailsIsAccepted() {
        PortfolioPosition bare = new PortfolioPosition(PositionKind.CASH_ACCOUNT, "Cuenta Ejemplo",
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), cop("700.00"), new SourceRef(SHA, 2, 9));

        PortfolioSnapshot snapshot = snapshot(LocalDate.of(2026, 3, 1), AS_OF, allFigures(), List.of(bare));

        assertThat(snapshot.positions()).containsExactly(bare);
    }

    @Test
    void thePositionsKeepTheirOrderAndCannotBeChangedFromOutside() {
        PortfolioPosition first = position(cop("100.00"), Optional.empty());
        PortfolioPosition second = position(cop("200.00"), Optional.empty());
        List<PortfolioPosition> positions = new ArrayList<>(List.of(first, second));
        PortfolioSnapshot snapshot = snapshot(LocalDate.of(2026, 3, 1), AS_OF, allFigures(), positions);

        positions.add(position(cop("300.00"), Optional.empty()));

        assertThat(snapshot.positions()).containsExactly(first, second);
        assertThatThrownBy(() -> snapshot.positions().add(first)).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void theFiguresAreCopiedAndCannotBeChangedFromOutside() {
        Map<PortfolioFigure, SourcedMoney> figures = allFigures();
        PortfolioSnapshot snapshot = snapshot(LocalDate.of(2026, 3, 1), AS_OF, figures, List.of());

        figures.remove(PortfolioFigure.CASH);

        assertThat(snapshot.figures()).containsOnlyKeys(PortfolioFigure.values());
        assertThatThrownBy(() -> snapshot.figures().remove(PortfolioFigure.CASH))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void aMissingDateIsRefused() {
        assertThatThrownBy(() -> new PortfolioSnapshot(SHA, BROKERAGE, MARCH_TO_THE_15TH, null, allFigures(),
                List.of(), ReconciliationStatus.RECONCILED))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("asOf");
    }
}
