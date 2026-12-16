package io.github.gerarc.arqueo.application.movement.utils;

import io.github.gerarc.arqueo.application.movement.utils.constants.MovementListBuilderConstants;
import io.github.gerarc.arqueo.domain.movement.model.MovementDirection;
import io.github.gerarc.arqueo.domain.movement.model.MovementFilter;
import io.github.gerarc.arqueo.domain.movement.model.MovementList;
import io.github.gerarc.arqueo.domain.movement.model.MovementQuery;
import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.model.*;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class MovementListBuilderTotalsTest {

    private static final UUID ACCOUNT = FactIds.account("example-bank", "SAVINGS", "g".repeat(64));
    private static final String SHA = "3".repeat(64);
    private static final DateRange JANUARY = new DateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));
    private static final MovementQuery ALL_JANUARY =
            new MovementQuery(Optional.empty(), JANUARY, MovementFilter.none());

    private static StatementLine line(String key, String amount, String currency, String description,
            TransactionType type, int row) {
        UUID documentId = FactIds.document(SHA);
        return new StatementLine(FactIds.statement(documentId, 1), documentId, SHA, LocalDate.of(2025, 1, 1), row,
                FactIds.movement(ACCOUNT, key), ACCOUNT, LocalDate.of(2025, 1, 10), Money.of(amount, currency),
                description, Optional.empty(), new SourceRef(SHA, 1, row), type, false);
    }

    @Test
    void totalsArePerCurrencyAndAddUpInflowsOutflowsAndNet() {
        List<StatementLine> lines = List.of(
                line("a", "1000.00", "COP", "Abono Uno", TransactionType.UNCLASSIFIED, 1),
                line("b", "-300.00", "COP", "Compra Uno", TransactionType.UNCLASSIFIED, 2),
                line("c", "-200.00", "COP", "Compra Dos", TransactionType.UNCLASSIFIED, 3),
                line("d", "50.00", "USD", "Abono Dolar", TransactionType.UNCLASSIFIED, 4));

        MovementList list = MovementListBuilder.build(lines, ALL_JANUARY);

        assertThat(list.totals()).hasSize(2);
        assertThat(list.totals().get(0).currency().getCurrencyCode()).isEqualTo("COP");
        assertThat(list.totals().get(0).count()).isEqualTo(3);
        assertThat(list.totals().get(0).inflows()).isEqualByComparingTo("1000.00");
        assertThat(list.totals().get(0).outflows()).isEqualByComparingTo("-500.00");
        assertThat(list.totals().get(0).net()).isEqualByComparingTo("500.00");
        assertThat(list.totals().get(1).currency().getCurrencyCode()).isEqualTo("USD");
        assertThat(list.totals().get(1).count()).isEqualTo(1);
    }

    @Test
    void theAnomalyFlagIsDecidedBeforeTheTextFilterLeavesOnlyTheBigMovement() {
        List<StatementLine> lines = new ArrayList<>();
        String[] amounts = {"-100.00", "-110.00", "-90.00", "-105.00", "-95.00", "-100.00"};
        for (int i = 0; i < amounts.length; i++) {
            lines.add(line("small" + i, amounts[i], "COP", "Compra Pequena " + i, TransactionType.PURCHASE, i + 1));
        }
        lines.add(line("big", "-5000.00", "COP", "Compra Gigante", TransactionType.PURCHASE, 7));
        MovementQuery onlyBig = new MovementQuery(Optional.empty(), JANUARY,
                new MovementFilter(Optional.of("gigante"), MovementDirection.ALL));

        MovementList list = MovementListBuilder.build(lines, onlyBig);

        assertThat(list.rows()).hasSize(1);
        MovementView big = list.rows().get(0);
        assertThat(big.description()).isEqualTo("Compra Gigante");
        assertThat(big.anomaly()).isTrue();
    }

    @Test
    void buildAllDoesNotTruncateWhileBuildCapsAtMaxRows() {
        List<StatementLine> lines = new ArrayList<>();
        for (int i = 0; i <= MovementListBuilderConstants.MAX_ROWS; i++) {
            lines.add(line("m" + i, "-1.00", "COP", "Cafe Ejemplo", TransactionType.UNCLASSIFIED, i + 1));
        }

        MovementList capped = MovementListBuilder.build(lines, ALL_JANUARY);
        MovementList all = MovementListBuilder.buildAll(lines, ALL_JANUARY);

        assertThat(capped.rows()).hasSize(MovementListBuilderConstants.MAX_ROWS);
        assertThat(capped.truncated()).isTrue();
        assertThat(capped.totals().get(0).count()).isEqualTo(MovementListBuilderConstants.MAX_ROWS + 1);
        assertThat(all.rows()).hasSize(MovementListBuilderConstants.MAX_ROWS + 1);
        assertThat(all.truncated()).isFalse();
    }
}
