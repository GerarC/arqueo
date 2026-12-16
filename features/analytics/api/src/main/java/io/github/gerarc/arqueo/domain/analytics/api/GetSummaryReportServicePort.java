package io.github.gerarc.arqueo.domain.analytics.api;

import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryReport;

/** Builds the summary of one currency in a range of days. */
public interface GetSummaryReportServicePort {

    SummaryReport getSummaryReport(SummaryQuery query);
}
