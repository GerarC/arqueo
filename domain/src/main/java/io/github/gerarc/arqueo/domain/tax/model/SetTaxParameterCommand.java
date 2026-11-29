package io.github.gerarc.arqueo.domain.tax.model;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

/** Request to set one numeric parameter of a year, or to empty it (no value, status EMPTY). */
public record SetTaxParameterCommand(int year, TaxParameterKey key, Optional<BigDecimal> value,
        ParameterStatus status) {

    public SetTaxParameterCommand {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(status, "status");
    }
}
