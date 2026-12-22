package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.migration;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.*;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.Sql;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class MigrationV0019Test {

    @TempDir
    Path directory;

    @Test
    void renamesStoredFiguresTurningChargesNegativeAndBacksUpFirst() throws IOException {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        String sha = "b".repeat(64);
        var statement = SyntheticData.statement(sha, SyntheticData.account(), 
                new StatementPeriod(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31)),
                List.of(SyntheticData.transaction(sha, LocalDate.of(2026, 3, 2), "-100.00", "Compra Ejemplo",
                        TransactionType.PURCHASE, null, 1, 14)));
        new DocumentCommandAdapter(database).saveImported(SyntheticData.importOf(sha, statement));
        // the four figures of the stored statement take names and values of the previous version
        old(database, "OPENING_BALANCE", "INTEREST_PAID", "1500.00");
        old(database, "CLOSING_BALANCE", "WITHHOLDING_TAX", "300.00");
        old(database, "TOTAL_CREDITS", "FINANCIAL_TRANSACTION_TAX", "0.00");
        old(database, "TOTAL_DEBITS", "CARD_MANAGEMENT_FEE", "-50.00");
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 19);

        new Migrator(database, Migrations.all()).migrate();

        assertThat(Sql.column(database, "SELECT name || '=' || amount FROM statement_figure ORDER BY name"))
                .containsExactly("FEE_CHARGED:management=50.00", "INTEREST_EARNED=1500.00",
                        "TAX:financial-transaction=0.00", "TAX:withholding=-300.00");
        try (Stream<Path> files = Files.walk(directory)) {
            assertThat(files.map(file -> file.getFileName().toString()))
                    .anyMatch(name -> name.contains(".before-v19-"));
        }
    }

    private static void old(SqliteDatabase database, String current, String name, String amount) {
        Sql.execute(database, "UPDATE statement_figure SET name = '" + name + "', amount = '" + amount
                + "' WHERE name = ?", current);
    }
}
