package io.github.gerarc.arqueo.domain.movement.model;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

/**
 * What the movements a query keeps add up to in one currency (amounts of different currencies are never mixed).
 *
 * @param currency the currency
 * @param count    how many movements
 * @param inflows  sum of the positive amounts
 * @param outflows sum of the negative amounts (negative or zero)
 * @param net      inflows plus outflows
 */
public record MovementTotals(Currency currency, int count, BigDecimal inflows, BigDecimal outflows,
        BigDecimal net) {

    public MovementTotals {
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(inflows, "inflows");
        Objects.requireNonNull(outflows, "outflows");
        Objects.requireNonNull(net, "net");
    }
}
