package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel;

import io.github.gerarc.arqueo.uikit.component.organism.model.SankeyLinkSpec;
import io.github.gerarc.arqueo.uikit.component.organism.model.SankeyNodeSpec;

import java.util.Currency;
import java.util.List;

/** What the flow tab shows: the diagram ready to draw and the two totals it balances. */
public record FlowVm(Currency currency, boolean empty, double income, double spending, boolean deficit,
        List<SankeyNodeSpec> nodes, List<SankeyLinkSpec> links) {
}
