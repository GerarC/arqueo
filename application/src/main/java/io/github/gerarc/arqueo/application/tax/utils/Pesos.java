package io.github.gerarc.arqueo.application.tax.utils;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.tax.model.TaxParameters;
import java.math.BigDecimal;
import java.util.Currency;
import java.util.Optional;

/** Converts an amount to pesos: pesos as they are, a foreign currency at the TRM of 31 December. */
public final class Pesos {

    public static final Currency COP = Currency.getInstance("COP");

    private Pesos() {
    }

    /** The amount in pesos; empty when it is foreign and the year has no TRM for its currency. */
    public static Optional<BigDecimal> of(Money money, TaxParameters parameters) {
        if (money.currency().equals(COP)) {
            return Optional.of(money.amount());
        }
        return parameters.trm(money.currency()).map(rate -> money.amount().multiply(rate));
    }
}
