package io.github.gerarc.arqueo.application.movement.utils;

import io.github.gerarc.arqueo.domain.movement.model.MovementTotals;
import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Adds up movements per currency (amounts of different currencies are never mixed). Pure. */
public final class MovementTotalsCalculator {

    private MovementTotalsCalculator() {
    }

    /** One total per currency present in the movements, ordered by currency code. */
    public static List<MovementTotals> of(List<MovementView> views) {
        Map<String, Sum> byCurrency = new TreeMap<>();
        for (MovementView view : views) {
            Currency currency = view.amount().currency();
            byCurrency.computeIfAbsent(currency.getCurrencyCode(), code -> new Sum(currency))
                    .add(view.amount().amount());
        }
        return byCurrency.values().stream().map(Sum::toTotals).toList();
    }

    private static final class Sum {
        private final Currency currency;
        private int count;
        private BigDecimal inflows = BigDecimal.ZERO;
        private BigDecimal outflows = BigDecimal.ZERO;

        Sum(Currency currency) {
            this.currency = currency;
        }

        void add(BigDecimal amount) {
            count++;
            if (amount.signum() > 0) {
                inflows = inflows.add(amount);
            } else {
                outflows = outflows.add(amount);
            }
        }

        MovementTotals toTotals() {
            return new MovementTotals(currency, count, inflows, outflows, inflows.add(outflows));
        }
    }
}
