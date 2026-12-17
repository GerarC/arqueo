package io.github.gerarc.arqueo.domain.portfolio.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.PositionKind;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * One position of the portfolio at the date of the newest statement.
 *
 * @param kind        what it is: cash, a share or a fund holding
 * @param label       public name (a ticker or a fund name)
 * @param quantity    number of units or shares, when the statement prints it
 * @param acquiredOn  purchase date, when the statement prints it
 * @param costPrice   price paid for one unit, when the statement prints it
 * @param unitPrice   price of one unit at the date of the statement, in the currency of the portfolio and with the
 *                    precision the statement prints (a fund unit has more decimals than a currency allows)
 * @param value       value of the position at that date
 * @param cost        what the position cost (quantity times cost price); empty when either is missing
 * @param gain        value minus cost; empty when there is no cost
 * @param gainPercent gain over cost, in percent; empty when there is no cost or it is zero
 * @param share       share of the whole portfolio, in percent
 */
public record PortfolioHolding(
        PositionKind kind,
        String label,
        Optional<BigDecimal> quantity,
        Optional<LocalDate> acquiredOn,
        Optional<Money> costPrice,
        Optional<BigDecimal> unitPrice,
        Money value,
        Optional<Money> cost,
        Optional<Money> gain,
        Optional<BigDecimal> gainPercent,
        BigDecimal share) {

    public PortfolioHolding {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(quantity, "quantity");
        Objects.requireNonNull(acquiredOn, "acquiredOn");
        Objects.requireNonNull(costPrice, "costPrice");
        Objects.requireNonNull(unitPrice, "unitPrice");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(cost, "cost");
        Objects.requireNonNull(gain, "gain");
        Objects.requireNonNull(gainPercent, "gainPercent");
        Objects.requireNonNull(share, "share");
    }
}
