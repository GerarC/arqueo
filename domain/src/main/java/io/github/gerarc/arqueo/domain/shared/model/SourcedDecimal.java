package io.github.gerarc.arqueo.domain.shared.model;

import java.math.BigDecimal;
import java.util.Objects;

/** A plain number (units, a percentage) together with the place in the source document it was read from. */
public record SourcedDecimal(BigDecimal value, SourceRef source) {

    public SourcedDecimal {
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(source, "source");
    }
}
