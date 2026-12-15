package io.github.gerarc.arqueo.application.planning.utils;

import io.github.gerarc.arqueo.application.analytics.utils.FlowClassifier;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.planning.model.FlowDiagram;
import io.github.gerarc.arqueo.domain.planning.model.FlowLink;
import io.github.gerarc.arqueo.domain.planning.model.FlowNode;
import io.github.gerarc.arqueo.domain.planning.model.FlowNodeKind;
import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Currency;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static io.github.gerarc.arqueo.application.planning.utils.constants.FlowDiagramConstants.DEFICIT_KEY;
import static io.github.gerarc.arqueo.application.planning.utils.constants.FlowDiagramConstants.INCOME_PREFIX;
import static io.github.gerarc.arqueo.application.planning.utils.constants.FlowDiagramConstants.MIN_SHARE;
import static io.github.gerarc.arqueo.application.planning.utils.constants.FlowDiagramConstants.NO_CATEGORY;
import static io.github.gerarc.arqueo.application.planning.utils.constants.FlowDiagramConstants.OTHER_INCOME_KEY;
import static io.github.gerarc.arqueo.application.planning.utils.constants.FlowDiagramConstants.OTHER_SPENDING_KEY;
import static io.github.gerarc.arqueo.application.planning.utils.constants.FlowDiagramConstants.SAVING_KEY;
import static io.github.gerarc.arqueo.application.planning.utils.constants.FlowDiagramConstants.SPENDING_PREFIX;
import static io.github.gerarc.arqueo.application.planning.utils.constants.FlowDiagramConstants.TOTAL_KEY;

/**
 * Builds the flow diagram from the flow rows of a currency and range. Pure. Every link carries an exact sum of
 * amounts (nothing is rounded), so what goes into a node always equals what comes out of it.
 */
public final class FlowDiagramCalculator {

    private FlowDiagramCalculator() {
    }

    public static FlowDiagram calculate(Currency currency, DateRange range, List<FlowRow> rows) {
        Money zero = Money.zero(currency);
        Map<Optional<UUID>, Money> income = new LinkedHashMap<>();
        Map<Optional<UUID>, Money> spending = new LinkedHashMap<>();
        for (FlowRow row : rows) {
            switch (FlowClassifier.classify(row)) {
                case INCOME -> income.merge(row.categoryId(), row.amount(), Money::plus);
                case EXPENSE -> spending.merge(row.categoryId(), row.amount().negate(), Money::plus);
                default -> { }
            }
        }
        Money totalIncome = sum(income, zero);
        Money totalSpending = sum(spending, zero);
        if (totalIncome.amount().signum() <= 0 && totalSpending.amount().signum() <= 0) {
            return new FlowDiagram(currency, range, totalIncome, totalSpending, List.of(), List.of());
        }

        List<FlowNode> nodes = new ArrayList<>();
        List<FlowLink> links = new ArrayList<>();
        Money through = totalIncome.amount().compareTo(totalSpending.amount()) >= 0 ? totalIncome : totalSpending;
        nodes.add(new FlowNode(TOTAL_KEY, FlowNodeKind.TOTAL, Optional.empty(), through));

        // Left side: the income by category, plus the deficit when the spending is larger.
        side(income, totalIncome, FlowNodeKind.INCOME_CATEGORY, FlowNodeKind.OTHER_INCOME, INCOME_PREFIX,
                OTHER_INCOME_KEY, nodes, links, true);
        if (totalSpending.amount().compareTo(totalIncome.amount()) > 0) {
            Money deficit = totalSpending.minus(totalIncome);
            nodes.add(new FlowNode(DEFICIT_KEY, FlowNodeKind.DEFICIT, Optional.empty(), deficit));
            links.add(new FlowLink(DEFICIT_KEY, TOTAL_KEY, deficit));
        }

        // Right side: the spending by category, plus what was left of the income.
        side(spending, totalSpending, FlowNodeKind.SPENDING_CATEGORY, FlowNodeKind.OTHER_SPENDING, SPENDING_PREFIX,
                OTHER_SPENDING_KEY, nodes, links, false);
        if (totalIncome.amount().compareTo(totalSpending.amount()) > 0) {
            Money saving = totalIncome.minus(totalSpending);
            nodes.add(new FlowNode(SAVING_KEY, FlowNodeKind.SAVING, Optional.empty(), saving));
            links.add(new FlowLink(TOTAL_KEY, SAVING_KEY, saving));
        }
        return new FlowDiagram(currency, range, totalIncome, totalSpending, nodes, links);
    }

    /**
     * Adds the nodes of one side, largest first. Categories below the minimum share of the side are grouped into one
     * "other" node (unless that would group a single category, which stays as it is).
     */
    private static void side(Map<Optional<UUID>, Money> amounts, Money total, FlowNodeKind kind, FlowNodeKind otherKind,
            String prefix, String otherKey, List<FlowNode> nodes, List<FlowLink> links, boolean towardsTotal) {
        if (total.amount().signum() <= 0) {
            return;
        }
        List<Map.Entry<Optional<UUID>, Money>> sorted = amounts.entrySet().stream()
                .sorted(Map.Entry.<Optional<UUID>, Money>comparingByValue(
                        Comparator.comparing((Money m) -> m.amount()).reversed())).toList();
        BigDecimal limit = total.amount().multiply(MIN_SHARE);
        List<Map.Entry<Optional<UUID>, Money>> small = sorted.stream()
                .filter(entry -> entry.getValue().amount().compareTo(limit) < 0).toList();
        boolean group = small.size() > 1;
        Money grouped = Money.zero(total.currency());
        for (Map.Entry<Optional<UUID>, Money> entry : sorted) {
            if (group && small.contains(entry)) {
                grouped = grouped.plus(entry.getValue());
                continue;
            }
            String key = prefix + entry.getKey().map(UUID::toString).orElse(NO_CATEGORY);
            add(new FlowNode(key, kind, entry.getKey(), entry.getValue()), nodes, links, towardsTotal);
        }
        if (group) {
            add(new FlowNode(otherKey, otherKind, Optional.empty(), grouped), nodes, links, towardsTotal);
        }
    }

    private static void add(FlowNode node, List<FlowNode> nodes, List<FlowLink> links, boolean towardsTotal) {
        nodes.add(node);
        links.add(towardsTotal ? new FlowLink(node.key(), TOTAL_KEY, node.value())
                : new FlowLink(TOTAL_KEY, node.key(), node.value()));
    }

    private static Money sum(Map<Optional<UUID>, Money> amounts, Money zero) {
        return amounts.values().stream().reduce(zero, Money::plus);
    }
}
