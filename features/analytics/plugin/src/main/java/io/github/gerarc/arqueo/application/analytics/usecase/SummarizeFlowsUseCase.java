package io.github.gerarc.arqueo.application.analytics.usecase;

import io.github.gerarc.arqueo.domain.analytics.api.SummarizeFlowsServicePort;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryReport;
import io.github.gerarc.arqueo.domain.analytics.utils.SummaryCalculator;
import java.util.List;

/** The summary of movements the caller has already read. */
public final class SummarizeFlowsUseCase implements SummarizeFlowsServicePort {

    @Override
    public SummaryReport summarizeFlows(SummaryQuery query, List<FlowRow> rows) {
        return SummaryCalculator.calculate(query, rows);
    }
}
