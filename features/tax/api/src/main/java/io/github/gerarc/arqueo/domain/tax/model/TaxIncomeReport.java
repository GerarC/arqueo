package io.github.gerarc.arqueo.domain.tax.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * The income and withholdings of a year in pesos, kept apart by origin: what the statements show (interest and
 * fund yields, withholdings, GMF) and what the user entered (form 220 figures, other income). Nothing is merged
 * silently; the warnings say what to look at.
 */
public record TaxIncomeReport(int year, BigDecimal laborGross, BigDecimal mandatoryHealth,
        BigDecimal mandatoryPension, BigDecimal voluntaryPensionAfc, BigDecimal laborWithholding,
        BigDecimal interestFromStatements, BigDecimal capitalManual, BigDecimal withholdingFromStatements,
        BigDecimal capitalWithholdingManual, BigDecimal gmfPaid, BigDecimal dividends,
        BigDecimal dividendWithholding, BigDecimal occasionalGains, List<TaxWarning> warnings) {

    public TaxIncomeReport {
        warnings = List.copyOf(warnings);
    }

    /** Every withholding of the year (form 210 box 132). */
    public BigDecimal totalWithholdings() {
        return laborWithholding.add(withholdingFromStatements).add(capitalWithholdingManual)
                .add(dividendWithholding);
    }
}
