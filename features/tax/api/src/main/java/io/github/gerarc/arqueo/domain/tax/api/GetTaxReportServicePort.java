package io.github.gerarc.arqueo.domain.tax.api;

import io.github.gerarc.arqueo.domain.tax.model.TaxReport;
import io.github.gerarc.arqueo.domain.tax.model.TaxReportQuery;

/** Builds the whole tax report of a year: obligation, equity, income, simulation, entries, checklist, warnings. */
public interface GetTaxReportServicePort {

    TaxReport getTaxReport(TaxReportQuery query);
}
