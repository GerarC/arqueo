package io.github.gerarc.arqueo.domain.portfolio.utils;

import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.shared.model.Fact;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.portfolio.model.Portfolio;
import io.github.gerarc.arqueo.domain.portfolio.model.PortfolioHolding;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedDecimal;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.statement.model.FundFigure;
import io.github.gerarc.arqueo.domain.statement.model.FundStatement;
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

    private static final Account FUND_ACCOUNT = Account.identify(
            new Institution("example-broker"), AccountKind.INVESTMENT_FUND, "900033334444");

    private static FundStatement fund(LocalDate from, LocalDate to, String opening, String closing, String units,
            String additions, String withdrawals, String yield) {
        SourceRef ref = new SourceRef(SHA, 4, 10);
        Map<FundFigure, SourcedMoney> figures = new EnumMap<>(FundFigure.class);
        figures.put(FundFigure.ADDITIONS, new SourcedMoney(money(additions, "COP"), ref));
        figures.put(FundFigure.WITHDRAWALS, new SourcedMoney(money(withdrawals, "COP"), ref));
        return new FundStatement(SHA, FUND_ACCOUNT, new StatementPeriod(from, to),
                new SourcedMoney(money(opening, "COP"), ref), new SourcedMoney(money(closing, "COP"), ref),
                new SourcedDecimal(BigDecimal.ZERO, ref), new SourcedDecimal(new BigDecimal(units), ref),
                new SourcedDecimal(new BigDecimal("100.5"), ref), figures, Optional.of(new SourcedDecimal(BigDecimal.ZERO, ref)),
                Optional.of(new SourcedDecimal(BigDecimal.ZERO, ref)), List.of(), ReconciliationStatus.RECONCILED,
                List.of(new Fact(FactKind.INVESTMENT_RETURN, "", new SourcedMoney(money(yield, "COP"), ref))));
    }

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
        assertThat(PortfolioCalculator.calculate(List.of(), List.of(), Map.of())).isEmpty();
    }

    @Test
    void aShareGetsItsCostGainAndShareOfTheTotal() {
        PortfolioSnapshot march = snapshot(MARCH, "COP",
                other(PositionKind.CASH_ACCOUNT, "CASH", "1000.00", "COP"),
                other(PositionKind.FUND, "FUND ONE", "5000.00", "COP"),
                share("AAA", "10", "100.00", "120.00", "1200.00"),
                share("BBB", "4", "50.00", "40.00", "160.00"));

        Portfolio portfolio = PortfolioCalculator.calculate(List.of(march), List.of(), Map.of()).orElseThrow();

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

        Portfolio portfolio = PortfolioCalculator.calculate(List.of(march), List.of(), Map.of()).orElseThrow();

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

        Portfolio portfolio = PortfolioCalculator.calculate(List.of(april, march), List.of(), Map.of()).orElseThrow();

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

        Portfolio portfolio = PortfolioCalculator.calculate(List.of(march, april), List.of(), Map.of()).orElseThrow();

        assertThat(portfolio.currency().getCurrencyCode()).isEqualTo("COP");
        assertThat(portfolio.history()).hasSize(1);
        assertThat(portfolio.total().amount()).isEqualByComparingTo("900.00");
    }

    @Test
    void aFundGetsItsUnitsUnitValueAndTheYieldOfTheStatementsRead() {
        FundStatement march = fund(LocalDate.of(2026, 3, 1), MARCH, "1000.00", "1520.00", "15.2", "500.00", "0.00",
                "20.00");
        FundStatement april = fund(LocalDate.of(2026, 4, 1), APRIL, "1520.00", "1410.00", "14.1", "0.00", "100.00",
                "-10.00");
        PortfolioSnapshot snapshot = snapshot(APRIL, "COP", other(PositionKind.FUND, "FUND ONE", "1410.00", "COP"));

        Portfolio portfolio = PortfolioCalculator.calculate(List.of(snapshot), List.of(march, april), Map.of()).orElseThrow();

        PortfolioHolding fund = portfolio.holdings().getFirst();
        assertThat(fund.quantity()).contains(new BigDecimal("14.1"));
        assertThat(fund.unitPrice().orElseThrow()).isEqualByComparingTo("100.5");
        // Capital: 1000 opening + 500 deposited - 100 withdrawn; yield: +20 and -10.
        assertThat(fund.cost().orElseThrow().amount()).isEqualByComparingTo("1400.00");
        assertThat(fund.gain().orElseThrow().amount()).isEqualByComparingTo("10.00");
        assertThat(fund.gainPercent().orElseThrow()).isEqualByComparingTo("0.71");
        assertThat(portfolio.equityGain()).isEmpty();
    }

    @Test
    void aFundTakesTheNameTheUserGaveItsAccountWhenNoSnapshotNamesIt() {
        FundStatement april = fund(LocalDate.of(2026, 4, 1), APRIL, "1520.00", "1410.00", "14.1", "0.00", "100.00",
                "-10.00");

        Portfolio portfolio = PortfolioCalculator.calculate(List.of(), List.of(april),
                Map.of(FUND_ACCOUNT.id(), "My fund")).orElseThrow();

        assertThat(portfolio.holdings()).singleElement().satisfies(fund -> {
            assertThat(fund.label()).isEqualTo("My fund");
            assertThat(fund.quantity()).contains(new BigDecimal("14.1"));
        });
        assertThat(portfolio.asOf()).isEqualTo(APRIL);
        assertThat(portfolio.funds().amount()).isEqualByComparingTo("1410.00");
        assertThat(portfolio.total().amount()).isEqualByComparingTo("1410.00");
        assertThat(portfolio.history()).singleElement().satisfies(p -> assertThat(p.funds()).isEqualByComparingTo("1410.00"));
    }

    @Test
    void aFundWithoutNameOrAliasIsNamedByItsInstitutionAndLastDigits() {
        FundStatement april = fund(LocalDate.of(2026, 4, 1), APRIL, "1520.00", "1410.00", "14.1", "0.00", "100.00",
                "-10.00");

        PortfolioHolding fund = PortfolioCalculator.calculate(List.of(), List.of(april), Map.of()).orElseThrow()
                .holdings().getFirst();

        assertThat(fund.label()).isEqualTo("example-broker ****4444");
    }

    @Test
    void aFundThatTheSnapshotListsWithoutAStatementKeepsOnlyItsValueAndAClosedFundIsLeftOut() {
        FundStatement closed = fund(LocalDate.of(2026, 4, 1), APRIL, "500.00", "0.00", "0", "0.00", "500.00", "0.00");
        PortfolioSnapshot snapshot = snapshot(APRIL, "COP", other(PositionKind.FUND, "FUND TWO", "999.00", "COP"));

        Portfolio portfolio = PortfolioCalculator.calculate(List.of(snapshot), List.of(closed), Map.of())
                .orElseThrow();

        assertThat(portfolio.holdings()).singleElement().satisfies(fund -> {
            assertThat(fund.label()).isEqualTo("FUND TWO");
            assertThat(fund.quantity()).isEmpty();
            assertThat(fund.gain()).isEmpty();
        });
        assertThat(portfolio.total().amount()).isEqualByComparingTo("999.00");
    }
}
