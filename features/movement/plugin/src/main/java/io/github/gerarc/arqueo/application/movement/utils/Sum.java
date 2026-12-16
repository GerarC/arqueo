package io.github.gerarc.arqueo.application.movement.utils;

import io.github.gerarc.arqueo.domain.movement.model.MovementTotals;

import java.math.BigDecimal;
import java.util.Currency;

public final class Sum {
    public final Currency currency;
    private int count;
    private BigDecimal inflows = BigDecimal.ZERO;
    private BigDecimal outflows = BigDecimal.ZERO;

    public Sum(Currency currency) {
        this.currency = currency;
    }

    public void add(BigDecimal amount) {
        count++;
        if (amount.signum() > 0) {
            inflows = inflows.add(amount);
        } else {
            outflows = outflows.add(amount);
        }
    }

    public MovementTotals toTotals() {
        return new MovementTotals(currency, count, inflows, outflows, inflows.add(outflows));
    }
}
