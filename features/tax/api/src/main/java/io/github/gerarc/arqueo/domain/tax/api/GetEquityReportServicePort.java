package io.github.gerarc.arqueo.domain.tax.api;

import io.github.gerarc.arqueo.domain.tax.model.EquityReport;

/** Builds the equity (assets and debts) at 31 December of a year. */
public interface GetEquityReportServicePort {

    EquityReport getEquityReport(int year);
}
