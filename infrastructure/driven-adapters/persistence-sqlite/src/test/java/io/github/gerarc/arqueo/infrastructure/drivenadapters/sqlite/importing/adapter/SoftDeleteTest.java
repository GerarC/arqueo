package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.AT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.account;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.importOf;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.sha256Of;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.statement;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.transaction;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.importing.model.DocumentImport;
import io.github.gerarc.arqueo.domain.importing.model.DocumentRejection;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.model.ImportCounts;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.adapter.StatementQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.Sql;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SoftDeleteTest {

    private static final Currency COP = Currency.getInstance("COP");

    private static final String SHA = sha256Of("synthetic statement to be withdrawn");
    private static final StatementPeriod MARCH =
            new StatementPeriod(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31));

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
    void softDeletedDocumentIsHiddenFromEveryRead() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);
        DocumentImport imported = importOf(SHA, statement(SHA, account(), MARCH, transactions()));
        commands.saveImported(imported);

        softDelete(database, SHA);

        assertThat(commands.findBySha256(SHA)).isEmpty();
        assertThat(new StatementQueryAdapter(database).findBySha256(SHA)).isEmpty();
        assertThat(new StatementQueryAdapter(database).findOverviews()).isEmpty();
        assertThat(commands.findOverlapping(FactIds.account(account()), COP, MARCH)).isEmpty();
        // The rows are kept; only the document is hidden.
        assertThat(Sql.count(database, "SELECT COUNT(*) FROM statement")).isEqualTo(1);
        assertThat(Sql.count(database, "SELECT COUNT(*) FROM movement")).isEqualTo(2);
    }

    @Test
    void reimportRevivesTheSameDocumentWithHigherVersionAndVisibleStatements() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);
        AccountStatement statement = statement(SHA, account(), MARCH, transactions());
        DocumentImport imported = importOf(SHA, statement);
        commands.saveImported(imported);
        long versionBeforeDelete = version(database);
        softDelete(database, SHA);

        ImportCounts counts = commands.saveImported(imported);

        assertThat(counts).isEqualTo(new ImportCounts(0, 2));
        assertThat(commands.findBySha256(SHA)).isPresent()
                .get().extracting(known -> known.documentId()).isEqualTo(FactIds.document(SHA));
        assertThat(commands.findBySha256(SHA).orElseThrow().status()).isEqualTo(DocumentStatus.IMPORTED);
        assertThat(Sql.count(database,
                "SELECT COUNT(*) FROM document WHERE sha256 = ? AND deleted_at IS NULL", SHA)).isEqualTo(1);
        assertThat(version(database)).isGreaterThan(versionBeforeDelete);
        List<io.github.gerarc.arqueo.domain.statement.model.Statement> revived =
                new StatementQueryAdapter(database).findBySha256(SHA);
        assertThat(revived).containsExactly(statement);
        assertThat(new StatementQueryAdapter(database).findOverviews()).hasSize(1);
    }

    @Test
    void softDeletedRejectionIsNoLongerListed() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);
        commands.saveRejected(new DocumentRejection(SHA, DocumentStatus.FAILED, "ROW_PARSE_FAILED",
                Map.of("page", "1"), AT));
        assertThat(new DocumentQueryAdapter(database).findRejected()).hasSize(1);

        softDelete(database, SHA);

        assertThat(new DocumentQueryAdapter(database).findRejected()).isEmpty();
        assertThat(commands.findBySha256(SHA)).isEmpty();
    }

    private static void softDelete(SqliteDatabase database, String sha) {
        Sql.execute(database, "UPDATE document SET deleted_at = ? WHERE sha256 = ?", AT.toString(), sha);
    }

    private static long version(SqliteDatabase database) {
        return Long.parseLong(Sql.text(database, "SELECT version FROM document WHERE sha256 = ?", SHA));
    }

    private static List<io.github.gerarc.arqueo.domain.statement.model.Transaction> transactions() {
        return List.of(
                transaction(SHA, LocalDate.of(2026, 3, 2), "-138000.00", "Compra Tienda Ejemplo",
                        TransactionType.PURCHASE, null, 1, 14),
                transaction(SHA, LocalDate.of(2026, 3, 5), "250000.50", "Abono Nomina Ejemplo",
                        TransactionType.PAYROLL_INCOME, null, 1, 15));
    }
}
