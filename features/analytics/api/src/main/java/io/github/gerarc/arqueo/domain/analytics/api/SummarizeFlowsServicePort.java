package io.github.gerarc.arqueo.domain.analytics.api;

import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryReport;
import java.util.List;

/** The summary of movements the caller has already read. */
public interface SummarizeFlowsServicePort {

    SummaryReport summarizeFlows(SummaryQuery query, List<FlowRow> rows);
}
