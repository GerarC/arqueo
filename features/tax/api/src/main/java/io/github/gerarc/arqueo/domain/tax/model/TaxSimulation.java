package io.github.gerarc.arqueo.domain.tax.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * A simulation of form 210 for employees: the depuration steps followed by the tax steps, with the figures that
 * matter. It is a working calculation, not the official form. A positive balance is to pay, a negative one is in
 * favor.
 */
public record TaxSimulation(int year, List<SimulationLine> lines, BigDecimal taxableIncome, BigDecimal generalTax,
        BigDecimal discounts, BigDecimal netTax, BigDecimal occasionalTax, BigDecimal totalDue,
        BigDecimal withholdings, BigDecimal balance, List<TaxWarning> warnings) {

    public TaxSimulation {
        lines = List.copyOf(lines);
        warnings = List.copyOf(warnings);
    }
}
