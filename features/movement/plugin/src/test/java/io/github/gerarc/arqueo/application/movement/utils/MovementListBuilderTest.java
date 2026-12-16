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
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class MovementListBuilderTest {

    private static final UUID SAVINGS = FactIds.account("example-bank", "SAVINGS", "c".repeat(64));
    private static final UUID CARD = FactIds.account("example-card", "CREDIT_CARD", "d".repeat(64));
    private static final String SHA_EARLY = "1".repeat(64);
    private static final String SHA_LATE = "2".repeat(64);
    private static final DateRange JANUARY = new DateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));
    private static final MovementQuery ALL_JANUARY =
            new MovementQuery(Optional.empty(), JANUARY, MovementFilter.none());

    private static StatementLine line(UUID account, String sha, LocalDate periodFrom, int row, String movementKey,
            LocalDate date, String amount, String description) {
        UUID documentId = FactIds.document(sha);
        return new StatementLine(FactIds.statement(documentId, 1), documentId, sha, periodFrom, row,
                FactIds.movement(account, movementKey), account, date, Money.of(amount, "COP"), description,
                Optional.empty(), new SourceRef(sha, 1, row));
    }

    @Test
    void movementsOutsideTheRangeAreLeftOut() {
        List<StatementLine> lines = List.of(
                line(SAVINGS, SHA_EARLY, LocalDate.of(2025, 1, 1), 1, "in", LocalDate.of(2025, 1, 10), "-5.00", "Inside"),
                line(SAVINGS, SHA_EARLY, LocalDate.of(2025, 1, 1), 2, "out", LocalDate.of(2025, 2, 1), "-5.00", "Outside"));

        MovementList list = MovementListBuilder.build(lines, ALL_JANUARY);

        assertThat(list.rows()).extracting(MovementView::description).containsExactly("Inside");
        assertThat(list.truncated()).isFalse();
    }

    @Test
    void theAccountFilterKeepsOnlyTheRequestedAccount() {
        List<StatementLine> lines = List.of(
                line(SAVINGS, SHA_EARLY, LocalDate.of(2025, 1, 1), 1, "s", LocalDate.of(2025, 1, 10), "-5.00", "Savings"),
                line(CARD, SHA_EARLY, LocalDate.of(2025, 1, 1), 2, "c", LocalDate.of(2025, 1, 11), "-7.00", "Card"));

        MovementList list = MovementListBuilder.build(lines,
                new MovementQuery(Optional.of(CARD), JANUARY, MovementFilter.none()));

        assertThat(list.rows()).extracting(MovementView::description).containsExactly("Card");
    }

    @Test
    void anAllAccountsQueryIncludesEveryAccount() {
        List<StatementLine> lines = List.of(
                line(SAVINGS, SHA_EARLY, LocalDate.of(2025, 1, 1), 1, "s", LocalDate.of(2025, 1, 10), "-5.00", "Savings"),
                line(CARD, SHA_EARLY, LocalDate.of(2025, 1, 1), 2, "c", LocalDate.of(2025, 1, 11), "-7.00", "Card"));

        MovementList list = MovementListBuilder.build(lines, ALL_JANUARY);

        assertThat(list.rows()).extracting(MovementView::accountId).containsExactlyInAnyOrder(SAVINGS, CARD);
    }

    @Test
    void aMovementInTwoStatementsIsOneRowWithThePrimarySourceFirst() {
        // The same movement is printed by the earlier statement (period starts in December) and the later one.
        List<StatementLine> lines = List.of(
                line(SAVINGS, SHA_LATE, LocalDate.of(2025, 1, 1), 4, "shared", LocalDate.of(2025, 1, 8), "-20.00", "Shared"),
                line(SAVINGS, SHA_EARLY, LocalDate.of(2024, 12, 1), 7, "shared", LocalDate.of(2025, 1, 8), "-20.00", "Shared"));

        MovementList list = MovementListBuilder.build(lines, ALL_JANUARY);

        assertThat(list.rows()).hasSize(1);
        assertThat(list.rows().get(0).sources()).containsExactly(
                new SourceRef(SHA_EARLY, 1, 7), new SourceRef(SHA_LATE, 1, 4));
    }

    @Test
    void theDirectionFilterIsAppliedToTheMergedMovement() {
        List<StatementLine> lines = List.of(
                line(SAVINGS, SHA_EARLY, LocalDate.of(2025, 1, 1), 1, "out", LocalDate.of(2025, 1, 5), "-5.00", "Out"),
                line(SAVINGS, SHA_EARLY, LocalDate.of(2025, 1, 1), 2, "in", LocalDate.of(2025, 1, 6), "9.00", "In"));

        MovementList inflows = MovementListBuilder.build(lines, new MovementQuery(Optional.empty(), JANUARY,
                new MovementFilter(Optional.empty(), MovementDirection.INFLOWS)));

        assertThat(inflows.rows()).extracting(MovementView::description).containsExactly("In");
    }

    @Test
    void rowsAreSortedByDateThenPrimarySha256ThenRowOrdinal() {
        List<StatementLine> lines = List.of(
                line(SAVINGS, SHA_LATE, LocalDate.of(2025, 1, 1), 1, "late-day", LocalDate.of(2025, 1, 20), "-1.00", "Late day"),
                line(SAVINGS, SHA_LATE, LocalDate.of(2025, 1, 1), 5, "same-b5", LocalDate.of(2025, 1, 10), "-1.00", "Same b5"),
                line(SAVINGS, SHA_EARLY, LocalDate.of(2025, 1, 1), 9, "same-a9", LocalDate.of(2025, 1, 10), "-1.00", "Same a9"),
                line(SAVINGS, SHA_LATE, LocalDate.of(2025, 1, 1), 2, "same-b2", LocalDate.of(2025, 1, 10), "-1.00", "Same b2"));

        MovementList list = MovementListBuilder.build(lines, ALL_JANUARY);

        assertThat(list.rows()).extracting(MovementView::description)
                .containsExactly("Same a9", "Same b2", "Same b5", "Late day");
    }

    @Test
    void moreThanMaxRowsIsTruncatedAndFlagged() {
        List<StatementLine> lines = new ArrayList<>();
        for (int i = 1; i <= MovementListBuilderConstants.MAX_ROWS + 1; i++) {
            lines.add(line(SAVINGS, SHA_EARLY, LocalDate.of(2025, 1, 1), i, "row-" + i,
                    LocalDate.of(2025, 1, 2), "-1.00", "Row " + i));
        }

        MovementList list = MovementListBuilder.build(lines, ALL_JANUARY);

        assertThat(list.rows()).hasSize(MovementListBuilderConstants.MAX_ROWS);
        assertThat(list.truncated()).isTrue();
    }

    @Test
    void exactlyMaxRowsIsNotTruncated() {
        List<StatementLine> lines = new ArrayList<>();
        for (int i = 1; i <= MovementListBuilderConstants.MAX_ROWS; i++) {
            lines.add(line(SAVINGS, SHA_EARLY, LocalDate.of(2025, 1, 1), i, "row-" + i,
                    LocalDate.of(2025, 1, 2), "-1.00", "Row " + i));
        }

        MovementList list = MovementListBuilder.build(lines, ALL_JANUARY);

        assertThat(list.rows()).hasSize(MovementListBuilderConstants.MAX_ROWS);
        assertThat(list.truncated()).isFalse();
    }
}
