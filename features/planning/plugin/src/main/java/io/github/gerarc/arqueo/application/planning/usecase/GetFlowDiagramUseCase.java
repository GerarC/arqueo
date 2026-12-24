package io.github.gerarc.arqueo.application.planning.usecase;

import io.github.gerarc.arqueo.domain.analytics.api.ListFlowRowsServicePort;
import io.github.gerarc.arqueo.application.planning.utils.FlowDiagramCalculator;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.planning.api.GetFlowDiagramServicePort;
import io.github.gerarc.arqueo.domain.planning.model.FlowDiagram;

import java.util.Objects;

/** Builds the diagram of where the income went, from the same movements and flow rules as the summary. */
public final class GetFlowDiagramUseCase implements GetFlowDiagramServicePort {

    private final ListFlowRowsServicePort analytics;

    public GetFlowDiagramUseCase(ListFlowRowsServicePort analytics) {
        this.analytics = Objects.requireNonNull(analytics, "analytics");
    }

    @Override
    public FlowDiagram getFlowDiagram(SummaryQuery query) {
        Objects.requireNonNull(query, "query");
        return FlowDiagramCalculator.calculate(query.currency(), query.range(),
                analytics.listFlowRows(query.currency(), query.range()).stream()
                        .filter(row -> query.includes(row.accountId())).toList());
    }
}
