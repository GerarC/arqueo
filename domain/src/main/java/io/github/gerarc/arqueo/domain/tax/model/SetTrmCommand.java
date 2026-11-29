package io.github.gerarc.arqueo.domain.tax.model;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;
import java.util.Optional;

/** Request to set the TRM of 31 December of a foreign currency in a year, or to remove it (no rate). */
public record SetTrmCommand(int year, Currency currency, Optional<BigDecimal> rate) {

    public SetTrmCommand {
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(rate, "rate");
    }
}
