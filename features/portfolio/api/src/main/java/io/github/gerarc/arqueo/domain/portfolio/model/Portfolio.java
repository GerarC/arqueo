package io.github.gerarc.arqueo.domain.portfolio.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * What the person holds at the broker: the positions of the newest statement of each brokerage account and how the
 * total moved over the statements. It is read from the statements and is not an account.
 *
 * @param currency    the currency of every figure
 * @param asOf        the date of the newest statement
 * @param holdings    the positions: shares first, then funds, then cash; the largest first inside each kind
 * @param equity      value of the shares
 * @param funds       value of the funds
 * @param cash        value of the cash
 * @param total       the whole portfolio
 * @param equityGain  gain of the shares that have a cost; empty when none has
 * @param equityGainPercent that gain over the cost of those shares, in percent
 * @param history     the portfolio at each statement date, oldest first
 */
public record Portfolio(
        Currency currency,
        LocalDate asOf,
        List<PortfolioHolding> holdings,
        Money equity,
        Money funds,
        Money cash,
        Money total,
        Optional<Money> equityGain,
        Optional<BigDecimal> equityGainPercent,
        List<PortfolioPoint> history,
        List<FundRates> fundRates) {

    public Portfolio {
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(asOf, "asOf");
        holdings = List.copyOf(holdings);
        Objects.requireNonNull(equity, "equity");
        Objects.requireNonNull(funds, "funds");
        Objects.requireNonNull(cash, "cash");
        Objects.requireNonNull(total, "total");
        Objects.requireNonNull(equityGain, "equityGain");
        Objects.requireNonNull(equityGainPercent, "equityGainPercent");
        history = List.copyOf(history);
        fundRates = List.copyOf(fundRates);
    }
}
