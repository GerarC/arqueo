package io.github.gerarc.arqueo.domain.tax.model;

import java.util.List;

/** The conditions of a year with their calculation, whether the person must file, and the warnings. */
public record FilingObligationReport(int year, List<FilingConditionResult> conditions, boolean obligated,
        List<TaxWarning> warnings) {

    public FilingObligationReport {
        conditions = List.copyOf(conditions);
        warnings = List.copyOf(warnings);
    }
}
