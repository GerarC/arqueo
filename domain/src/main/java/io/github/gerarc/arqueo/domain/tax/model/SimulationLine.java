package io.github.gerarc.arqueo.domain.tax.model;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

/** One step of the calculation: a code the UI translates, the amount in pesos and the form 210 box when known. */
public record SimulationLine(String code, BigDecimal pesos, Optional<Integer> box) {

    public SimulationLine {
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(pesos, "pesos");
        Objects.requireNonNull(box, "box");
    }
}
