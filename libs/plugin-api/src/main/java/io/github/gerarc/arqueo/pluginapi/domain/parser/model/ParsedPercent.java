package io.github.gerarc.arqueo.pluginapi.domain.parser.model;

import java.math.BigDecimal;
import java.util.Objects;

/** A percentage and where it was read (contract 4). */
public record ParsedPercent(BigDecimal value, Position at) {

    public ParsedPercent {
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(at, "at");
    }
}
