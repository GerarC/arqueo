package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.mapper;

import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.planning.model.FlowDiagram;
import io.github.gerarc.arqueo.domain.planning.model.FlowLink;
import io.github.gerarc.arqueo.domain.planning.model.FlowNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.CategoryNames;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel.FlowVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.uikit.component.organism.model.SankeyLinkSpec;
import io.github.gerarc.arqueo.uikit.component.organism.model.SankeyNodeSpec;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.utils.constants.FlowMapperConstants.DEFICIT_COLOR;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.utils.constants.FlowMapperConstants.INCOME_COLOR;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.utils.constants.FlowMapperConstants.LEFT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.utils.constants.FlowMapperConstants.MIDDLE;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.utils.constants.FlowMapperConstants.OTHER_COLOR;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.utils.constants.FlowMapperConstants.RIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.utils.constants.FlowMapperConstants.SAVING_COLOR;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.utils.constants.FlowMapperConstants.SPENDING_COLORS;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.utils.constants.FlowMapperConstants.TOTAL_COLOR;

/** Turns a flow diagram into what the Sankey chart draws: labels, tooltips, columns and colours. */
public final class FlowMapper {

    private final Messages messages;
    private final MoneyFormat money;

    public FlowMapper(Messages messages, MoneyFormat money) {
        this.messages = messages;
        this.money = money;
    }

    public FlowVm map(FlowDiagram diagram, List<Category> categories) {
        CategoryNames names = new CategoryNames(messages);
        names.update(categories);
        Map<String, Integer> colors = new HashMap<>();
        List<SankeyNodeSpec> nodes = new ArrayList<>();
        int spendingIndex = 0;
        for (FlowNode node : diagram.nodes()) {
            int color;
            int column;
            switch (node.kind()) {
                case INCOME_CATEGORY, OTHER_INCOME -> {
                    color = node.kind() == io.github.gerarc.arqueo.domain.planning.model.FlowNodeKind.OTHER_INCOME
                            ? OTHER_COLOR : INCOME_COLOR;
                    column = LEFT;
                }
                case DEFICIT -> {
                    color = DEFICIT_COLOR;
                    column = LEFT;
                }
                case TOTAL -> {
                    color = TOTAL_COLOR;
                    column = MIDDLE;
                }
                case SAVING -> {
                    color = SAVING_COLOR;
                    column = RIGHT;
                }
                case OTHER_SPENDING -> {
                    color = OTHER_COLOR;
                    column = RIGHT;
                }
                default -> {
                    color = SPENDING_COLORS[spendingIndex++ % SPENDING_COLORS.length];
                    column = RIGHT;
                }
            }
            colors.put(node.key(), color);
            String label = label(node, names);
            double value = node.value().amount().doubleValue();
            nodes.add(new SankeyNodeSpec(node.key(), label, column, value, color,
                    label + ": " + money.format(value, diagram.currency()) + share(node, diagram)));
        }
        List<SankeyLinkSpec> links = new ArrayList<>();
        Map<String, SankeyNodeSpec> byKey = new HashMap<>();
        nodes.forEach(node -> byKey.put(node.key(), node));
        for (FlowLink link : diagram.links()) {
            SankeyNodeSpec from = byKey.get(link.sourceKey());
            SankeyNodeSpec to = byKey.get(link.targetKey());
            // A band takes the colour of the node that is not the total in the middle.
            int color = colors.get(from.column() == MIDDLE ? link.targetKey() : link.sourceKey());
            double value = link.value().amount().doubleValue();
            links.add(new SankeyLinkSpec(link.sourceKey(), link.targetKey(), value, color,
                    from.label() + " > " + to.label() + ": " + money.format(value, diagram.currency())));
        }
        boolean deficit = diagram.nodes().stream()
                .anyMatch(node -> node.kind() == io.github.gerarc.arqueo.domain.planning.model.FlowNodeKind.DEFICIT);
        return new FlowVm(diagram.currency(), diagram.empty(), diagram.income().amount().doubleValue(),
                diagram.spending().amount().doubleValue(), deficit, nodes, links);
    }

    private String label(FlowNode node, CategoryNames names) {
        return switch (node.kind()) {
            case TOTAL -> messages.get("planning.flow.total");
            case SAVING -> messages.get("planning.flow.saving");
            case DEFICIT -> messages.get("planning.flow.deficit");
            case OTHER_INCOME, OTHER_SPENDING -> messages.get("planning.flow.other");
            case INCOME_CATEGORY, SPENDING_CATEGORY -> node.categoryId()
                    .flatMap(names::find).orElseGet(() -> messages.get("profile.uncategorised"));
        };
    }

    /** " (12.3 %)": the node's share of the money that flowed through, for the nodes that make up a side. */
    private String share(FlowNode node, FlowDiagram diagram) {
        BigDecimal total = switch (node.kind()) {
            case INCOME_CATEGORY, OTHER_INCOME -> diagram.income().amount();
            case SPENDING_CATEGORY, OTHER_SPENDING -> diagram.spending().amount();
            default -> BigDecimal.ZERO;
        };
        if (total.signum() <= 0) {
            return "";
        }
        BigDecimal percent = node.value().amount().multiply(BigDecimal.valueOf(100))
                .divide(total, 1, RoundingMode.HALF_UP);
        return " (" + percent.toPlainString() + " %)";
    }
}
