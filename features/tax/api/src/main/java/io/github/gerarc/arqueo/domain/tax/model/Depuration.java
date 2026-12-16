package io.github.gerarc.arqueo.domain.tax.model;

import java.math.BigDecimal;
import java.util.List;

/** The depuration of the general cédula: every step with its amount, and the taxable income that results. */
public record Depuration(int year, List<SimulationLine> lines, BigDecimal taxableGeneral, List<TaxWarning> warnings) {

    public Depuration {
        lines = List.copyOf(lines);
        warnings = List.copyOf(warnings);
    }
}
