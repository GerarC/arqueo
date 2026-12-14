package io.github.gerarc.arqueo.domain.planning.model;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.util.Currency;
import java.util.List;
import java.util.Objects;

/**
 * Where the income went in a range: income by category, through one total node, to spending by category and what
 * was saved. When the spending is larger than the income the difference shows up as a deficit node on the income
 * side, so every node's inflow equals its outflow. Internal transfers, card payments and fund movements never count
 * (the same flow rules as the summary).
 *
 * @param income   the income of the range
 * @param spending the spending of the range (positive)
 */
public record FlowDiagram(Currency currency, DateRange range, Money income, Money spending, List<FlowNode> nodes,
        List<FlowLink> links) {

    public FlowDiagram {
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(range, "range");
        Objects.requireNonNull(income, "income");
        Objects.requireNonNull(spending, "spending");
        nodes = List.copyOf(nodes);
        links = List.copyOf(links);
    }

    /** Whether there is nothing to draw. */
    public boolean empty() {
        return links.isEmpty();
    }
}
