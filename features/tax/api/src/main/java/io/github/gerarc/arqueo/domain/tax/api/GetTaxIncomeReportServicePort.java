package io.github.gerarc.arqueo.domain.tax.api;

import io.github.gerarc.arqueo.domain.tax.model.TaxIncomeReport;

/** Builds the income and withholdings of a year from the statements and the manual entries. */
public interface GetTaxIncomeReportServicePort {

    TaxIncomeReport getTaxIncomeReport(int year);
}
