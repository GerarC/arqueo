package io.github.gerarc.arqueo.domain.planning.api;

import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.planning.model.FlowDiagram;

/** Builds the diagram of where the income of a currency and range went. */
public interface GetFlowDiagramServicePort {

    FlowDiagram getFlowDiagram(SummaryQuery query);
}
