package io.github.gerarc.arqueo.application.planning.utils;

import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.planning.model.FlowDiagram;
import io.github.gerarc.arqueo.domain.planning.model.FlowLink;
import io.github.gerarc.arqueo.domain.planning.model.FlowNode;
import io.github.gerarc.arqueo.domain.planning.model.FlowNodeKind;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** The flow diagram balances in every case: what goes into a node equals what comes out (synthetic figures). */
class FlowDiagramCalculatorTest {

    private static final Currency COP = Currency.getInstance("COP");
    private static final DateRange RANGE = new DateRange(LocalDate.of(2031, 1, 1), LocalDate.of(2031, 3, 31));
    private static final UUID ACCOUNT = UUID.fromString("00000000-0000-0000-0000-000000000007");
    private static final UUID FOOD = UUID.fromString("00000000-0000-0000-0000-0000000000a1");

    private static FlowRow row(String amount, TransactionType type, UUID category) {
        return new FlowRow(UUID.randomUUID(), ACCOUNT, LocalDate.of(2031, 2, 10), Money.of(amount, "COP"), type,
                false, "synthetic", Optional.ofNullable(category));
    }

    private static FlowDiagram diagram(FlowRow... rows) {
        return FlowDiagramCalculator.calculate(COP, RANGE, List.of(rows));
    }

    private static BigDecimal flow(FlowDiagram diagram, String key, boolean incoming) {
        return diagram.links().stream().filter(link -> (incoming ? link.targetKey() : link.sourceKey()).equals(key))
                .map(FlowLink::value).map(Money::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static void assertBalanced(FlowDiagram diagram) {
        for (FlowNode node : diagram.nodes()) {
            switch (node.kind()) {
                case INCOME_CATEGORY, OTHER_INCOME, DEFICIT ->
                        assertThat(flow(diagram, node.key(), false)).isEqualByComparingTo(node.value().amount());
                case SPENDING_CATEGORY, OTHER_SPENDING, SAVING ->
                        assertThat(flow(diagram, node.key(), true)).isEqualByComparingTo(node.value().amount());
                case TOTAL -> {
                    assertThat(flow(diagram, node.key(), true)).isEqualByComparingTo(node.value().amount());
                    assertThat(flow(diagram, node.key(), false)).isEqualByComparingTo(node.value().amount());
                }
            }
        }
    }

    @Test
    void incomeLargerThanSpendingLeavesASavingNodeAndBalances() {
        FlowDiagram diagram = diagram(
                row("1000", TransactionType.PAYROLL_INCOME, null),
                row("-300", TransactionType.PURCHASE, FOOD),
                row("-100", TransactionType.PURCHASE, null));

        assertBalanced(diagram);
        assertThat(diagram.nodes()).extracting(FlowNode::kind).contains(FlowNodeKind.SAVING)
                .doesNotContain(FlowNodeKind.DEFICIT);
        assertThat(diagram.nodes().stream().filter(n -> n.kind() == FlowNodeKind.SAVING).findFirst().orElseThrow()
                .value().amount()).isEqualByComparingTo("600");
    }

    @Test
    void spendingLargerThanIncomeShowsTheDeficitInsteadOfHidingIt() {
        FlowDiagram diagram = diagram(
                row("200", TransactionType.PAYROLL_INCOME, null),
                row("-500", TransactionType.PURCHASE, FOOD));

        assertBalanced(diagram);
        assertThat(diagram.nodes()).extracting(FlowNode::kind).contains(FlowNodeKind.DEFICIT)
                .doesNotContain(FlowNodeKind.SAVING);
        assertThat(diagram.nodes().stream().filter(n -> n.kind() == FlowNodeKind.DEFICIT).findFirst().orElseThrow()
                .value().amount()).isEqualByComparingTo("300");
    }

    @Test
    void smallCategoriesAreGroupedButASingleSmallOneKeepsItsOwnNode() {
        List<FlowRow> rows = new ArrayList<>();
        rows.add(row("10000", TransactionType.PAYROLL_INCOME, null));
        rows.add(row("-5000", TransactionType.PURCHASE, FOOD));
        // Two tiny categories (each below 3 % of the spending) are grouped.
        rows.add(row("-20", TransactionType.PURCHASE, UUID.fromString("00000000-0000-0000-0000-0000000000b1")));
        rows.add(row("-30", TransactionType.PURCHASE, UUID.fromString("00000000-0000-0000-0000-0000000000b2")));

        FlowDiagram grouped = FlowDiagramCalculator.calculate(COP, RANGE, rows);

        assertBalanced(grouped);
        assertThat(grouped.nodes()).extracting(FlowNode::kind).contains(FlowNodeKind.OTHER_SPENDING);
        assertThat(grouped.nodes().stream().filter(n -> n.kind() == FlowNodeKind.OTHER_SPENDING).findFirst()
                .orElseThrow().value().amount()).isEqualByComparingTo("50");

        rows.removeLast();
        FlowDiagram single = FlowDiagramCalculator.calculate(COP, RANGE, rows);

        assertThat(single.nodes()).extracting(FlowNode::kind).doesNotContain(FlowNodeKind.OTHER_SPENDING);
        assertBalanced(single);
    }

    @Test
    void internalMovementsAreIgnoredAndNothingToShowGivesAnEmptyDiagram() {
        FlowDiagram diagram = diagram(row("-5000", TransactionType.INTERNAL_TRANSFER, null),
                row("-700", TransactionType.CARD_PAYMENT, null));

        assertThat(diagram.empty()).isTrue();
    }
}
