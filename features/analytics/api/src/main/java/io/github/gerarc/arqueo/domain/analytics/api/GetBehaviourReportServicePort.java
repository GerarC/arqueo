package io.github.gerarc.arqueo.domain.analytics.api;

import io.github.gerarc.arqueo.domain.analytics.model.BehaviourReport;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;

/** Tells when the money is spent in one currency and range of days. */
public interface GetBehaviourReportServicePort {

    BehaviourReport getBehaviourReport(SummaryQuery query);
}
