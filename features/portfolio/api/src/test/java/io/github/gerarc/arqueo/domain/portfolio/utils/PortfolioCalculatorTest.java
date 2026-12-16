package io.github.gerarc.arqueo.domain.portfolio.utils;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.portfolio.model.Portfolio;
import io.github.gerarc.arqueo.domain.portfolio.model.PortfolioHolding;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioFigure;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioPosition;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioSnapshot;
import io.github.gerarc.arqueo.domain.statement.model.PositionKind;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/** Invented data: a made-up broker, tickers, prices and amounts. */
class PortfolioCalculatorTest {

    private static final String SHA = "8".repeat(64);
    private static final Account BROKER = Account.identify(
            new Institution("example-broker"), AccountKind.BROKERAGE, "900011112222");
    private static final LocalDate MARCH = LocalDate.of(2026, 3, 31);
    private static final LocalDate APRIL = LocalDate.of(2026, 4, 30);

    private static Money money(String amount, String currency) {
        return Money.of(amount, currency);
    }

    private static PortfolioPosition share(String ticker, String quantity, String cost, String price, String value) {
        return new PortfolioPosition(PositionKind.EQUITY, ticker, Optional.of(new BigDecimal(quantity)),
                Optional.of(money(price, "COP")), cost == null ? Optional.empty() : Optional.of(money(cost, "COP")),
                Optional.of(LocalDate.of(2025, 1, 10)), money(value, "COP"), new SourceRef(SHA, 3, 9));
    }

    private static PortfolioPosition other(PositionKind kind, String label, String value, String currency) {
        return new PortfolioPosition(kind, label, Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), money(value, currency), new SourceRef(SHA, 3, 12));
    }

    private static PortfolioSnapshot snapshot(LocalDate asOf, String currency, PortfolioPosition... positions) {
        Map<PortfolioFigure, SourcedMoney> figures = new EnumMap<>(PortfolioFigure.class);
        for (PortfolioFigure figure : PortfolioFigure.values()) {
            figures.put(figure, new SourcedMoney(money("0.00", currency), new SourceRef(SHA, 1, 1)));
        }
        return new PortfolioSnapshot(SHA, BROKER, new StatementPeriod(asOf.withDayOfMonth(1), asOf), asOf, figures,
                List.of(positions), ReconciliationStatus.RECONCILED);
    }

    @Test
    void nothingToShowWithoutSnapshots() {
        assertThat(PortfolioCalculator.calculate(List.of())).isEmpty();
    }

    @Test
    void aShareGetsItsCostGainAndShareOfTheTotal() {
        PortfolioSnapshot march = snapshot(MARCH, "COP",
                other(PositionKind.CASH_ACCOUNT, "CASH", "1000.00", "COP"),
                other(PositionKind.FUND, "FUND ONE", "5000.00", "COP"),
                share("AAA", "10", "100.00", "120.00", "1200.00"),
                share("BBB", "4", "50.00", "40.00", "160.00"));

        Portfolio portfolio = PortfolioCalculator.calculate(List.of(march)).orElseThrow();

        assertThat(portfolio.holdings()).extracting(PortfolioHolding::label)
                .containsExactly("AAA", "BBB", "FUND ONE", "CASH");
        PortfolioHolding aaa = portfolio.holdings().getFirst();
        assertThat(aaa.cost()).contains(money("1000.00", "COP"));
        assertThat(aaa.gain()).contains(money("200.00", "COP"));
        assertThat(aaa.gainPercent()).contains(new BigDecimal("20.00"));
        assertThat(aaa.share()).isEqualByComparingTo("16.30");
        assertThat(portfolio.total().amount()).isEqualByComparingTo("7360.00");
        assertThat(portfolio.equity().amount()).isEqualByComparingTo("1360.00");
        assertThat(portfolio.funds().amount()).isEqualByComparingTo("5000.00");
        assertThat(portfolio.cash().amount()).isEqualByComparingTo("1000.00");
        // 200 gained on AAA and 40 lost on BBB, over a cost of 1000 + 200.
        assertThat(portfolio.equityGain().orElseThrow().amount()).isEqualByComparingTo("160.00");
        assertThat(portfolio.equityGainPercent().orElseThrow()).isEqualByComparingTo("13.33");
    }

    @Test
    void aShareWithoutCostPriceHasNoGainAndDoesNotBreakTheTotals() {
        PortfolioSnapshot march = snapshot(MARCH, "COP", share("AAA", "10", null, "120.00", "1200.00"));

        Portfolio portfolio = PortfolioCalculator.calculate(List.of(march)).orElseThrow();

        PortfolioHolding holding = portfolio.holdings().getFirst();
        assertThat(holding.cost()).isEmpty();
        assertThat(holding.gain()).isEmpty();
        assertThat(holding.gainPercent()).isEmpty();
        assertThat(portfolio.equityGain()).isEmpty();
        assertThat(portfolio.equity().amount()).isEqualByComparingTo("1200.00");
    }

    @Test
    void theHoldingsAreTheNewestSnapshotAndTheHistoryHasOnePointPerDate() {
        PortfolioSnapshot march = snapshot(MARCH, "COP", share("AAA", "10", "100.00", "110.00", "1100.00"),
                other(PositionKind.FUND, "FUND ONE", "2000.00", "COP"));
        PortfolioSnapshot april = snapshot(APRIL, "COP", share("AAA", "10", "100.00", "130.00", "1300.00"),
                other(PositionKind.FUND, "FUND ONE", "2500.00", "COP"));

        Portfolio portfolio = PortfolioCalculator.calculate(List.of(april, march)).orElseThrow();

        assertThat(portfolio.asOf()).isEqualTo(APRIL);
        assertThat(portfolio.total().amount()).isEqualByComparingTo("3800.00");
        assertThat(portfolio.history()).extracting(p -> p.date()).containsExactly(MARCH, APRIL);
        assertThat(portfolio.history().getFirst().total()).isEqualByComparingTo("3100.00");
        assertThat(portfolio.history().getLast().equity()).isEqualByComparingTo("1300.00");
    }

    @Test
    void snapshotsInAnotherCurrencyThanTheNewestAreLeftOut() {
        PortfolioSnapshot march = snapshot(MARCH, "USD", other(PositionKind.CASH_ACCOUNT, "CASH", "10.00", "USD"));
        PortfolioSnapshot april = snapshot(APRIL, "COP", other(PositionKind.CASH_ACCOUNT, "CASH", "900.00", "COP"));

        Portfolio portfolio = PortfolioCalculator.calculate(List.of(march, april)).orElseThrow();

        assertThat(portfolio.currency().getCurrencyCode()).isEqualTo("COP");
        assertThat(portfolio.history()).hasSize(1);
        assertThat(portfolio.total().amount()).isEqualByComparingTo("900.00");
    }
}
