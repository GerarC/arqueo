package io.github.gerarc.arqueo.domain.tax.api;

import io.github.gerarc.arqueo.domain.tax.model.FilingObligationQuery;
import io.github.gerarc.arqueo.domain.tax.model.FilingObligationReport;

/** Evaluates the conditions of art. 592 ET with the stored data and the year's parameters. */
public interface EvaluateFilingObligationServicePort {

    FilingObligationReport evaluateFilingObligation(FilingObligationQuery query);
}
