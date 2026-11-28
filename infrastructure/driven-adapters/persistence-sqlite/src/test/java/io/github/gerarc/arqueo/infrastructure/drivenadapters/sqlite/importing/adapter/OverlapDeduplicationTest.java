package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.account;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.importOf;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.otherAccount;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.sha256Of;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.statement;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.transaction;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.importing.model.ImportCounts;
import io.github.gerarc.arqueo.domain.importing.model.OverlappingStatement;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.statement.utils.MovementKeys;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.Sql;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Two statements of the same account whose periods overlap. Both list the same legitimately repeated rows
 * (two identical purchases on the same day) and the same shared transfer, and each lists one row the other
 * does not. Every expectation below is invented data.
 */
class OverlapDeduplicationTest {

    private static final String SHA_A = sha256Of("synthetic statement A, January first half");
    private static final String SHA_B = sha256Of("synthetic statement B, January second half");
    private static final String SHA_OTHER_ACCOUNT = sha256Of("synthetic statement of another account");
    private static final String SHA_MARCH = sha256Of("synthetic statement of March");
    private static final StatementPeriod PERIOD_A =
            new StatementPeriod(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));
    private static final StatementPeriod PERIOD_B =
            new StatementPeriod(LocalDate.of(2026, 1, 15), LocalDate.of(2026, 2, 15));
    private static final String PURCHASE = "Compra Tienda Ejemplo";

    private Path directory;

    @BeforeEach
    void newDirectory() {
        directory = newWorkingDirectory();
    }

    @AfterEach
    void removeDirectory() {
        removeWorkingDirectory(directory);
    }

    @Test
    void repeatedLegitimateRowsStayAtTheMaximumOccurrenceNotTheSum() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);

        ImportCounts first = commands.saveImported(importOf(SHA_A, statementA()));
        ImportCounts second = commands.saveImported(importOf(SHA_B, statementB()));

        assertThat(first).isEqualTo(new ImportCounts(4, 0));
        assertThat(second).isEqualTo(new ImportCounts(1, 3));
        assertThat(Sql.count(database, "SELECT COUNT(*) FROM movement")).isEqualTo(5);
        assertThat(Sql.count(database, "SELECT COUNT(*) FROM movement WHERE description_key = ?",
                TextNormalizer.key(PURCHASE))).isEqualTo(2);
        assertThat(Sql.count(database, "SELECT MAX(occurrence) FROM movement WHERE description_key = ?",
                TextNormalizer.key(PURCHASE))).isEqualTo(2);
    }

    @Test
    void everySharedMovementHasOneSourcePerStatementAndOnlyOneSideHasTheRest() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);
        commands.saveImported(importOf(SHA_A, statementA()));
        commands.saveImported(importOf(SHA_B, statementB()));

        assertThat(Sql.count(database, "SELECT COUNT(*) FROM movement_source")).isEqualTo(8);
        // Two repeated purchases and the shared transfer appear in both statements.
        assertThat(Sql.count(database,
                "SELECT COUNT(*) FROM (SELECT movement_id FROM movement_source GROUP BY movement_id"
                        + " HAVING COUNT(DISTINCT statement_id) = 2)")).isEqualTo(3);
        // The row only in statement A and the row only in statement B have a single source each.
        assertThat(Sql.count(database,
                "SELECT COUNT(*) FROM movement m WHERE (SELECT COUNT(*) FROM movement_source ms"
                        + " WHERE ms.movement_id = m.id) = 1")).isEqualTo(2);
    }

    @Test
    void resultDoesNotDependOnTheImportOrder() {
        SqliteDatabase forward = SyntheticData.openDatabase(directory.resolve("forward"));
        SqliteDatabase reverse = SyntheticData.openDatabase(directory.resolve("reverse"));

        DocumentCommandAdapter forwardCommands = new DocumentCommandAdapter(forward);
        ImportCounts forwardA = forwardCommands.saveImported(importOf(SHA_A, statementA()));
        ImportCounts forwardB = forwardCommands.saveImported(importOf(SHA_B, statementB()));

        DocumentCommandAdapter reverseCommands = new DocumentCommandAdapter(reverse);
        ImportCounts reverseB = reverseCommands.saveImported(importOf(SHA_B, statementB()));
        ImportCounts reverseA = reverseCommands.saveImported(importOf(SHA_A, statementA()));

        String movements = "SELECT id FROM movement ORDER BY id";
        String sources = "SELECT id FROM movement_source ORDER BY id";
        assertThat(Sql.column(reverse, movements)).containsExactlyElementsOf(Sql.column(forward, movements));
        assertThat(Sql.column(reverse, sources)).containsExactlyElementsOf(Sql.column(forward, sources));
        assertThat(forwardA.newMovements() + forwardB.newMovements())
                .isEqualTo(reverseA.newMovements() + reverseB.newMovements());
        assertThat(reverseB).isEqualTo(new ImportCounts(4, 0));
        assertThat(reverseA).isEqualTo(new ImportCounts(1, 3));
    }

    @Test
    void overlapQueryReturnsTheOtherStatementWithItsKeysRebuiltInOrder() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);
        commands.saveImported(importOf(SHA_A, statementA()));
        // Same account, no overlap with PERIOD_B.
        commands.saveImported(importOf(SHA_MARCH, statement(SHA_MARCH, account(),
                new StatementPeriod(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31)),
                List.of(transaction(SHA_MARCH, LocalDate.of(2026, 3, 3), "-9000.00", "Cargo Ejemplo",
                        TransactionType.MANAGEMENT_FEE, null, 1, 2)))));
        // Another account with the same period as B.
        commands.saveImported(importOf(SHA_OTHER_ACCOUNT, statement(SHA_OTHER_ACCOUNT, otherAccount(), PERIOD_B,
                List.of(transaction(SHA_OTHER_ACCOUNT, LocalDate.of(2026, 1, 20), "-50000.00", PURCHASE,
                        TransactionType.PURCHASE, null, 1, 1)))));

        List<OverlappingStatement> overlapping = commands.findOverlapping(FactIds.account(account()), PERIOD_B);

        assertThat(overlapping).hasSize(1);
        OverlappingStatement other = overlapping.get(0);
        assertThat(other.documentId()).isEqualTo(FactIds.document(SHA_A));
        assertThat(other.statementId()).isEqualTo(FactIds.statement(FactIds.document(SHA_A), 0));
        assertThat(other.period()).isEqualTo(PERIOD_A);
        assertThat(other.keys()).isEqualTo(MovementKeys.of(statementA().transactions()));
    }

    @Test
    void overlapQueryOfAnAccountWithoutStatementsIsEmpty() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        new DocumentCommandAdapter(database).saveImported(importOf(SHA_A, statementA()));

        assertThat(new DocumentCommandAdapter(database)
                .findOverlapping(FactIds.account(otherAccount()), PERIOD_B)).isEmpty();
    }

    private static io.github.gerarc.arqueo.domain.statement.model.AccountStatement statementA() {
        return statement(SHA_A, account(), PERIOD_A, List.of(
                transaction(SHA_A, LocalDate.of(2026, 1, 18), "-20000.00", "Pago Servicio Ejemplo",
                        TransactionType.THIRD_PARTY_TRANSFER, null, 1, 10),
                transaction(SHA_A, LocalDate.of(2026, 1, 20), "-50000.00", PURCHASE,
                        TransactionType.PURCHASE, null, 1, 11),
                transaction(SHA_A, LocalDate.of(2026, 1, 20), "-50000.00", PURCHASE,
                        TransactionType.PURCHASE, null, 1, 12),
                transaction(SHA_A, LocalDate.of(2026, 1, 25), "138000.00", "Abono Ejemplo",
                        TransactionType.INTERNAL_TRANSFER, null, 1, 13)));
    }

    private static io.github.gerarc.arqueo.domain.statement.model.AccountStatement statementB() {
        return statement(SHA_B, account(), PERIOD_B, List.of(
                transaction(SHA_B, LocalDate.of(2026, 1, 20), "-50000.00", PURCHASE,
                        TransactionType.PURCHASE, null, 1, 7),
                transaction(SHA_B, LocalDate.of(2026, 1, 20), "-50000.00", PURCHASE,
                        TransactionType.PURCHASE, null, 1, 8),
                transaction(SHA_B, LocalDate.of(2026, 1, 25), "138000.00", "Abono Ejemplo",
                        TransactionType.INTERNAL_TRANSFER, null, 1, 9),
                transaction(SHA_B, LocalDate.of(2026, 2, 3), "-7000.00", "Cargo Ejemplo",
                        TransactionType.MANAGEMENT_FEE, null, 2, 2)));
    }
}
