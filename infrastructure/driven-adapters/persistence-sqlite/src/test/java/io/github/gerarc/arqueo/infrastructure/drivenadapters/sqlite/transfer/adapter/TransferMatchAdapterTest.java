package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.transfer.adapter;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.cop;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.importOf;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.sha256Of;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.statement.utils.MovementKeys;
import io.github.gerarc.arqueo.domain.transfer.model.InternalTransferView;
import io.github.gerarc.arqueo.domain.transfer.model.TransferCandidate;
import io.github.gerarc.arqueo.domain.transfer.model.TransferMatch;
import io.github.gerarc.arqueo.domain.transfer.model.TransferMatchStatus;
import io.github.gerarc.arqueo.domain.transfer.model.TransferPair;
import io.github.gerarc.arqueo.domain.transfer.utils.constants.TransferMatchConstants;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.exception.SqliteAdapterException;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.Sql;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The transfer_match table through its adapters (V0004). Invented data: three made-up savings accounts, descriptions
 * and amounts. Each movement sits in a statement that goes through the real import path.
 */
class TransferMatchAdapterTest {

    private static final Instant AT = Instant.parse("2026-06-01T09:00:00Z");
    private static final Instant LATER = Instant.parse("2026-06-02T09:00:00Z");
    private static final StatementPeriod MARCH =
            new StatementPeriod(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31));
    private static final StatementPeriod DECEMBER =
            new StatementPeriod(LocalDate.of(2025, 12, 1), LocalDate.of(2025, 12, 31));
    private static final Account FIRST = SyntheticData.account();
    private static final Account SECOND = SyntheticData.otherAccount();
    private static final Account THIRD =
            Account.identify(SyntheticData.INSTITUTION, AccountKind.SAVINGS, "900055556666");
    private static final String FIRST_MARCH_SHA = sha256Of("first account, March");
    private static final String SECOND_MARCH_SHA = sha256Of("second account, March");
    private static final String THIRD_MARCH_SHA = sha256Of("third account, March");
    private static final String FIRST_DECEMBER_SHA = sha256Of("first account, December");
    private static final String SECOND_DECEMBER_SHA = sha256Of("second account, December");

    private static final List<Transaction> FIRST_MARCH = List.of(
            SyntheticData.transaction(FIRST_MARCH_SHA, LocalDate.of(2026, 3, 10), "-150000.00",
                    "Transferencia Ejemplo", TransactionType.UNCLASSIFIED, null, 2, 3),
            SyntheticData.transaction(FIRST_MARCH_SHA, LocalDate.of(2026, 3, 12), "-20000.00",
                    "Transferencia Ejemplo Dos", TransactionType.UNCLASSIFIED, null, 2, 4));
    private static final List<Transaction> SECOND_MARCH = List.of(
            SyntheticData.transaction(SECOND_MARCH_SHA, LocalDate.of(2026, 3, 10), "150000.00",
                    "Transferencia Ejemplo", TransactionType.UNCLASSIFIED, null, 2, 3));
    private static final List<Transaction> THIRD_MARCH = List.of(
            SyntheticData.transaction(THIRD_MARCH_SHA, LocalDate.of(2026, 3, 12), "20000.00",
                    "Transferencia Ejemplo Tres", TransactionType.UNCLASSIFIED, null, 2, 3));
    private static final List<Transaction> FIRST_DECEMBER = List.of(
            SyntheticData.transaction(FIRST_DECEMBER_SHA, LocalDate.of(2025, 12, 30), "-5000.00",
                    "Transferencia Ejemplo Diciembre", TransactionType.UNCLASSIFIED, null, 2, 3));
    private static final List<Transaction> SECOND_DECEMBER = List.of(
            SyntheticData.transaction(SECOND_DECEMBER_SHA, LocalDate.of(2025, 12, 30), "5000.00",
                    "Transferencia Ejemplo Diciembre", TransactionType.UNCLASSIFIED, null, 2, 3));

    private Path directory;
    private SqliteDatabase database;
    private TransferMatchCommandAdapter commands;
    private TransferMatchQueryAdapter queries;

    @BeforeEach
    void newDatabaseWithFiveStatements() {
        directory = newWorkingDirectory();
        database = SyntheticData.openDatabase(directory);
        DocumentCommandAdapter documents = new DocumentCommandAdapter(database);
        documents.saveImported(importOf(FIRST_MARCH_SHA,
                SyntheticData.statement(FIRST_MARCH_SHA, FIRST, MARCH, FIRST_MARCH)));
        documents.saveImported(importOf(SECOND_MARCH_SHA,
                SyntheticData.statement(SECOND_MARCH_SHA, SECOND, MARCH, SECOND_MARCH)));
        documents.saveImported(importOf(THIRD_MARCH_SHA,
                SyntheticData.statement(THIRD_MARCH_SHA, THIRD, MARCH, THIRD_MARCH)));
        documents.saveImported(importOf(FIRST_DECEMBER_SHA,
                SyntheticData.statement(FIRST_DECEMBER_SHA, FIRST, DECEMBER, FIRST_DECEMBER)));
        documents.saveImported(importOf(SECOND_DECEMBER_SHA,
                SyntheticData.statement(SECOND_DECEMBER_SHA, SECOND, DECEMBER, SECOND_DECEMBER)));
        commands = new TransferMatchCommandAdapter(database);
        queries = new TransferMatchQueryAdapter(database);
    }

    @AfterEach
    void removeDirectory() {
        removeWorkingDirectory(directory);
    }

    private static UUID movementId(Account account, List<Transaction> statementMovements, int index) {
        return FactIds.movement(FactIds.account(account), MovementKeys.of(statementMovements).get(index).value());
    }

    /** Outflow 150.000 of the first account, inflow 150.000 of the second, both on 10 March. */
    private static final UUID OUT_MARCH = movementId(FIRST, FIRST_MARCH, 0);
    private static final UUID OUT_MARCH_TWO = movementId(FIRST, FIRST_MARCH, 1);
    private static final UUID IN_MARCH = movementId(SECOND, SECOND_MARCH, 0);
    private static final UUID IN_MARCH_THIRD = movementId(THIRD, THIRD_MARCH, 0);
    private static final UUID OUT_DECEMBER = movementId(FIRST, FIRST_DECEMBER, 0);
    private static final UUID IN_DECEMBER = movementId(SECOND, SECOND_DECEMBER, 0);

    private static TransferMatch match(UUID outflow, UUID inflow) {
        return new TransferMatch(UUID.randomUUID(), outflow, inflow, TransferMatchConstants.RULE_SAME_DAY_SAME_AMOUNT,
                TransferMatchStatus.ACTIVE);
    }

    private static Set<UUID> ids(List<TransferCandidate> candidates) {
        return candidates.stream().map(TransferCandidate::movementId).collect(Collectors.toSet());
    }

    @Test
    void everyLiveMovementIsACandidateUntilItIsPartOfAnActiveMatch() {
        assertThat(queries.findUnmatchedCandidates()).hasSize(6);

        commands.saveNew(List.of(match(OUT_MARCH, IN_MARCH)), AT);

        assertThat(ids(queries.findUnmatchedCandidates()))
                .doesNotContain(OUT_MARCH, IN_MARCH)
                .contains(OUT_MARCH_TWO, IN_MARCH_THIRD, OUT_DECEMBER, IN_DECEMBER)
                .hasSize(4);
    }

    @Test
    void aSavedMatchIsListedAsAnActiveTransferWithBothSidesAndTheirSources() {
        TransferMatch saved = match(OUT_MARCH, IN_MARCH);
        commands.saveNew(List.of(saved), AT);

        List<InternalTransferView> views = queries.findActive(OptionalInt.empty());

        assertThat(views).singleElement().satisfies(view -> {
            assertThat(view.matchId()).isEqualTo(saved.id());
            assertThat(view.outflow().movementId()).isEqualTo(OUT_MARCH);
            assertThat(view.outflow().amount()).isEqualTo(cop("-150000.00"));
            assertThat(view.outflow().sources()).containsExactly(new SourceRef(FIRST_MARCH_SHA, 2, 3));
            assertThat(view.inflow().movementId()).isEqualTo(IN_MARCH);
            assertThat(view.inflow().amount()).isEqualTo(cop("150000.00"));
        });
        assertThat(Sql.text(database, "SELECT rule_code FROM transfer_match")).isEqualTo("SAME_DAY_SAME_AMOUNT");
        assertThat(Sql.text(database, "SELECT status FROM transfer_match")).isEqualTo("ACTIVE");
    }

    @Test
    void findActiveKeepsOnlyTheTransfersBookedInTheRequestedYear() {
        TransferMatch march = match(OUT_MARCH, IN_MARCH);
        TransferMatch december = match(OUT_DECEMBER, IN_DECEMBER);
        commands.saveNew(List.of(march, december), AT);

        assertThat(queries.findActive(OptionalInt.of(2026))).extracting(InternalTransferView::matchId)
                .containsExactly(march.id());
        assertThat(queries.findActive(OptionalInt.of(2025))).extracting(InternalTransferView::matchId)
                .containsExactly(december.id());
        assertThat(queries.findActive(OptionalInt.empty())).hasSize(2);
        assertThat(queries.findActive(OptionalInt.of(2024))).isEmpty();
    }

    @Test
    void aRemovedMatchKeepsItsPairAsKnownButIsNoLongerActiveOrACandidate() {
        TransferMatch saved = match(OUT_MARCH, IN_MARCH);
        commands.saveNew(List.of(saved), AT);

        commands.markRemoved(saved.id(), LATER);

        assertThat(queries.findExistingPairs()).containsExactly(new TransferPair(OUT_MARCH, IN_MARCH));
        assertThat(queries.findActive(OptionalInt.empty())).isEmpty();
        assertThat(queries.findUnmatchedCandidates()).hasSize(6);
    }

    @Test
    void markRemovedKeepsTheRowWithStatusRemovedAndBumpsItsVersion() {
        TransferMatch saved = match(OUT_MARCH, IN_MARCH);
        commands.saveNew(List.of(saved), AT);

        commands.markRemoved(saved.id(), LATER);

        assertThat(Sql.count(database, "SELECT COUNT(*) FROM transfer_match")).isEqualTo(1);
        assertThat(Sql.text(database, "SELECT status FROM transfer_match")).isEqualTo("REMOVED");
        assertThat(Sql.text(database, "SELECT version FROM transfer_match")).isEqualTo("2");
        assertThat(Sql.text(database, "SELECT updated_at FROM transfer_match")).isEqualTo(LATER.toString());
    }

    @Test
    void existsIsTrueOnlyWhileTheMatchIsActive() {
        TransferMatch saved = match(OUT_MARCH, IN_MARCH);
        commands.saveNew(List.of(saved), AT);
        assertThat(queries.exists(saved.id())).isTrue();

        commands.markRemoved(saved.id(), LATER);

        assertThat(queries.exists(saved.id())).isFalse();
        assertThat(queries.exists(UUID.randomUUID())).isFalse();
    }

    @Test
    void aMovementCannotBeTheOutflowOfTwoActiveMatches() {
        commands.saveNew(List.of(match(OUT_MARCH, IN_MARCH)), AT);

        assertThatThrownBy(() -> commands.saveNew(List.of(match(OUT_MARCH, IN_MARCH_THIRD)), LATER))
                .isInstanceOf(SqliteAdapterException.class);
        assertThat(Sql.count(database, "SELECT COUNT(*) FROM transfer_match")).isEqualTo(1);
    }

    @Test
    void aMovementCannotBeTheInflowOfTwoActiveMatches() {
        commands.saveNew(List.of(match(OUT_MARCH, IN_MARCH)), AT);

        assertThatThrownBy(() -> commands.saveNew(List.of(match(OUT_MARCH_TWO, IN_MARCH)), LATER))
                .isInstanceOf(SqliteAdapterException.class);
        assertThat(Sql.count(database, "SELECT COUNT(*) FROM transfer_match")).isEqualTo(1);
    }

    @Test
    void aRemovedMatchFreesItsMovementsForANewActiveMatch() {
        TransferMatch saved = match(OUT_MARCH, IN_MARCH);
        commands.saveNew(List.of(saved), AT);
        commands.markRemoved(saved.id(), LATER);

        commands.saveNew(List.of(match(OUT_MARCH, IN_MARCH_THIRD)), LATER);

        assertThat(queries.findActive(OptionalInt.empty())).singleElement()
                .satisfies(view -> assertThat(view.inflow().movementId()).isEqualTo(IN_MARCH_THIRD));
    }

    @Test
    void thePairOfARemovedMatchCannotBeStoredAgainAsANewRow() {
        TransferMatch saved = match(OUT_MARCH, IN_MARCH);
        commands.saveNew(List.of(saved), AT);
        commands.markRemoved(saved.id(), LATER);

        assertThatThrownBy(() -> commands.saveNew(List.of(match(OUT_MARCH, IN_MARCH)), LATER))
                .isInstanceOf(SqliteAdapterException.class);
        assertThat(Sql.count(database, "SELECT COUNT(*) FROM transfer_match")).isEqualTo(1);
    }

    @Test
    void aBatchWithAConflictingMatchStoresNothingOfThatBatch() {
        assertThatThrownBy(() -> commands.saveNew(List.of(
                match(OUT_MARCH, IN_MARCH),
                match(OUT_MARCH, IN_MARCH_THIRD)), AT))
                .isInstanceOf(SqliteAdapterException.class);

        assertThat(Sql.count(database, "SELECT COUNT(*) FROM transfer_match")).isZero();
        assertThat(queries.findExistingPairs()).isEmpty();
    }
}
