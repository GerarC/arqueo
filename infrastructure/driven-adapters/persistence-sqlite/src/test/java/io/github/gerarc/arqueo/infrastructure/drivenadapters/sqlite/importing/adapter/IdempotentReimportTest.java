package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.account;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.importOf;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.sha256Of;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.statement;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.transaction;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.model.ImportCounts;
import io.github.gerarc.arqueo.domain.importing.model.KnownDocument;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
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

class IdempotentReimportTest {

    private static final String SHA = sha256Of("synthetic statement for reimport");
    private static final String FACT_COUNTS = "SELECT (SELECT COUNT(*) FROM movement) || '|'"
            + " || (SELECT COUNT(*) FROM movement_source) || '|' || (SELECT COUNT(*) FROM statement) || '|'"
            + " || (SELECT COUNT(*) FROM statement_figure) || '|' || (SELECT COUNT(*) FROM account)";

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
    void savingTheSameDocumentTwiceCountsMovementsAsNewThenAsMatched() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);
        var imported = importOf(SHA, statement(SHA, account(), period(), transactions()));

        ImportCounts first = commands.saveImported(imported);
        ImportCounts second = commands.saveImported(imported);

        assertThat(first).isEqualTo(new ImportCounts(4, 0));
        assertThat(second).isEqualTo(new ImportCounts(0, 4));
    }

    @Test
    void secondSaveAddsNoFactRows() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);
        var imported = importOf(SHA, statement(SHA, account(), period(), transactions()));
        commands.saveImported(imported);
        String before = Sql.text(database, FACT_COUNTS);

        commands.saveImported(imported);

        // movement 4, movement_source 4, statement 1, statement_figure 4 (no optional components), account 1.
        assertThat(before).isEqualTo("4|4|1|4|1");
        assertThat(Sql.text(database, FACT_COUNTS)).isEqualTo(before);
    }

    @Test
    void documentIsKnownAsImportedWithItsDeterministicId() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);
        var imported = importOf(SHA, statement(SHA, account(), period(), transactions()));
        commands.saveImported(imported);
        commands.saveImported(imported);

        KnownDocument known = commands.findBySha256(SHA).orElseThrow();

        assertThat(known.status()).isEqualTo(DocumentStatus.IMPORTED);
        assertThat(known.documentId()).isEqualTo(FactIds.document(SHA));
        assertThat(known.parserId()).contains(SyntheticData.PARSER_ID);
        assertThat(Sql.count(database, "SELECT COUNT(*) FROM document")).isEqualTo(1);
    }

    private static StatementPeriod period() {
        return new StatementPeriod(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31));
    }

    private static List<io.github.gerarc.arqueo.domain.statement.model.Transaction> transactions() {
        return List.of(
                transaction(SHA, LocalDate.of(2026, 3, 2), "-138000.00", "Compra Tienda Ejemplo",
                        TransactionType.PURCHASE, "362000.00", 1, 14),
                transaction(SHA, LocalDate.of(2026, 3, 5), "250000.50", "Abono Nomina Ejemplo",
                        TransactionType.PAYROLL_INCOME, "612000.50", 1, 15),
                transaction(SHA, LocalDate.of(2026, 3, 9), "-10000.00", "Cuota Ejemplo",
                        TransactionType.CARD_PAYMENT, null, 2, 3),
                transaction(SHA, LocalDate.of(2026, 3, 10), "-5000.00", "Comision Ejemplo",
                        TransactionType.COMMISSION, "597000.50", 2, 4));
    }
}
