package io.github.gerarc.arqueo.domain.tax.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * Gross equity and debts at 31 December (form 210 boxes 29 to 31): the lines, the totals in pesos (lines with no
 * TRM are left out and a warning says so) and the warnings.
 */
public record EquityReport(int year, List<EquityLine> assets, List<EquityLine> debts, BigDecimal grossEquity,
        BigDecimal debtsTotal, BigDecimal netEquity, List<TaxWarning> warnings) {

    public EquityReport {
        assets = List.copyOf(assets);
        debts = List.copyOf(debts);
        warnings = List.copyOf(warnings);
    }
}
