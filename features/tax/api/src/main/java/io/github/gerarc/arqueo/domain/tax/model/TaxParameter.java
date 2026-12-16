package io.github.gerarc.arqueo.domain.tax.model;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

/** One parameter value with its status. An EMPTY status has no value; any other status has one. */
public record TaxParameter(Optional<BigDecimal> value, ParameterStatus status) {

    public TaxParameter {
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(status, "status");
        if (value.isPresent() == (status == ParameterStatus.EMPTY)) {
            throw new IllegalArgumentException("a value goes with CONFIRMED/UNCONFIRMED, never with EMPTY");
        }
    }

    public static TaxParameter empty() {
        return new TaxParameter(Optional.empty(), ParameterStatus.EMPTY);
    }

    public static TaxParameter of(BigDecimal value, ParameterStatus status) {
        return new TaxParameter(Optional.of(value), status);
    }
}
