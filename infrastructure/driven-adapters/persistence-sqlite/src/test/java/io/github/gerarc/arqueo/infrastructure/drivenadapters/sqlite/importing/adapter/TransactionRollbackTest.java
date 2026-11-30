package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.account;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.importOf;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.sha256Of;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.statement;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.transaction;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.gerarc.arqueo.domain.importing.model.DocumentImport;
import io.github.gerarc.arqueo.domain.importing.model.DocumentIssue;
import io.github.gerarc.arqueo.domain.importing.model.ImportCounts;
import io.github.gerarc.arqueo.domain.importing.model.ImportedStatement;
import io.github.gerarc.arqueo.domain.importing.model.Severity;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.MovementKey;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.statement.utils.MovementKeys;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.exception.SqliteAdapterException;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.Sql;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import java.nio.file.Path;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TransactionRollbackTest {

    private static final String SHA = sha256Of("synthetic statement that fails midway");
    private static final StatementPeriod MARCH =
            new StatementPeriod(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31));
    private static final List<String> FACT_TABLES = List.of(
            "document", "document_issue", "document_issue_param", "account", "statement", "statement_figure",
            "movement", "movement_source");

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
    void failureAfterTheMovementsWereWrittenLeavesNoRowAndIsWrapped() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        // Test-only fault injection: this trigger exists in the test database only, not in the schema. saveImported
        // writes the document, its issues, the account, the statement, its figures and every movement before the
        // first movement_source insert, so the trigger fails it after all those writes, inside the same transaction.
        Sql.execute(database, "CREATE TRIGGER synthetic_abort_on_source BEFORE INSERT ON movement_source"
                + " BEGIN SELECT RAISE(ABORT, 'synthetic failure'); END");
        DocumentImport imported = importOf(SHA, statement(SHA, account(), MARCH, transactions()),
                List.of(new DocumentIssue(Severity.WARNING, "SYNTHETIC_NOTE", Map.of("page", "1"))));
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);

        assertThatThrownBy(() -> commands.saveImported(imported))
                .isInstanceOf(SqliteAdapterException.class)
                .hasCauseInstanceOf(SQLException.class);

        for (String table : FACT_TABLES) {
            assertThat(Sql.count(database, "SELECT COUNT(*) FROM " + table)).as(table).isZero();
        }
        // Once the fault is gone the same document imports cleanly: nothing half-written blocks it.
        Sql.execute(database, "DROP TRIGGER synthetic_abort_on_source");
        assertThat(commands.saveImported(imported)).isEqualTo(new ImportCounts(3, 0));
        assertThat(commands.findBySha256(SHA)).isPresent();
    }

    @Test
    void movementThatViolatesAColumnConstraintFailsTheWholeDocument() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        AccountStatement statement = statement(SHA, account(), MARCH, transactions());
        // The second key carries a currency code that is not three letters: the movement table rejects it.
        List<MovementKey> keys = new java.util.ArrayList<>(MovementKeys.of(statement.transactions()));
        MovementKey broken = keys.get(1);
        keys.set(1, new MovementKey(broken.date(), broken.amount(), "COPX", broken.descriptionKey(),
                broken.occurrence()));
        DocumentImport imported = new DocumentImport(FactIds.document(SHA), SHA, SyntheticData.PARSER_ID,
                List.of(new ImportedStatement(0, statement, keys)), List.of(), SyntheticData.AT);
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);

        // INSERT ... ON CONFLICT DO NOTHING ignores duplicates only, so the movement.currency CHECK fails loudly.
        assertThatThrownBy(() -> commands.saveImported(imported))
                .isInstanceOf(SqliteAdapterException.class)
                .hasCauseInstanceOf(SQLException.class)
                .satisfies(error -> assertThat(error.getCause().getMessage()).containsIgnoringCase("CHECK"));

        for (String table : FACT_TABLES) {
            assertThat(Sql.count(database, "SELECT COUNT(*) FROM " + table)).as(table).isZero();
        }
        assertThat(commands.findBySha256(SHA)).isEmpty();
    }

    private static List<io.github.gerarc.arqueo.domain.statement.model.Transaction> transactions() {
        return List.of(
                transaction(SHA, LocalDate.of(2026, 3, 2), "-138000.00", "Compra Tienda Ejemplo",
                        TransactionType.PURCHASE, null, 1, 14),
                transaction(SHA, LocalDate.of(2026, 3, 5), "250000.50", "Abono Nomina Ejemplo",
                        TransactionType.PAYROLL_INCOME, null, 1, 15),
                transaction(SHA, LocalDate.of(2026, 3, 9), "-10000.00", "Cuota Ejemplo",
                        TransactionType.CARD_PAYMENT, null, 2, 3));
    }
}
