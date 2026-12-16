package io.github.gerarc.arqueo.domain.analytics.api;

import io.github.gerarc.arqueo.domain.analytics.model.RecurringReport;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;

/** Finds the movements that come back in one currency and range, and projects the balance from them. */
public interface GetRecurringReportServicePort {

    RecurringReport getRecurringReport(SummaryQuery query);
}
