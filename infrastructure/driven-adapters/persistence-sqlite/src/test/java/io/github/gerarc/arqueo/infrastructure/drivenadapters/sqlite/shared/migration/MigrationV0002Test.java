package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.migration;

import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.adapter.AccountQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.movement.adapter.MovementQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.adapter.StatementQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.Sql;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.*;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Upgrading a database that holds data from V0001 to V0002. The V0001-only state is reproduced from a real open
 * by dropping the V0002 table and its schema_version row, because the SqliteDatabase constructor is private and
 * open always applies every migration. Every name, number and amount is invented.
 */
class MigrationV0002Test {

    private static final String V1_RESOURCE = "db/migration/V0001__initial_schema.sql";
    private static final String SHA = sha256Of("synthetic statement for the V0002 upgrade");
    private static final StatementPeriod APRIL =
            new StatementPeriod(LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 30));
    private static final DateRange APRIL_RANGE =
            new DateRange(LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 30));

    private Path directory;
    private Path file;

    @BeforeEach
    void newDirectory() {
        directory = newWorkingDirectory();
        file = directory.resolve("arqueo.db");
    }

    @AfterEach
    void removeDirectory() {
        removeWorkingDirectory(directory);
    }

    @Test
    void upgradeFromV0001KeepsTheStoredStatementAndMovementsAndAddsAnEmptyAliasTable() throws IOException {
        AccountStatement statement = statement(SHA, account(), APRIL, List.of(
                transaction(SHA, LocalDate.of(2026, 4, 3), "-20000.00", "Compra Tienda Ejemplo",
                        TransactionType.PURCHASE, "480000.00", 1, 5),
                transaction(SHA, LocalDate.of(2026, 4, 9), "150000.00", "Abono Ejemplo",
                        TransactionType.INTERNAL_TRANSFER, null, 2, 1)));
        SqliteDatabase database = atVersionOne(statement);
        // The current readers need the current schema: what was stored is what must survive the upgrade unchanged.
        var readBefore = java.util.List.<Statement>of(statement);
        String checksumBefore = Sql.text(database, "SELECT checksum_sha256 FROM schema_version WHERE version = 1");

        SqliteDatabase upgraded = SqliteDatabase.open(file);

        assertThat(Sql.column(upgraded, "SELECT version FROM schema_version ORDER BY version"))
                .containsExactly("1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22");
        assertThat(Sql.text(upgraded, "SELECT description FROM schema_version WHERE version = 2"))
                .isEqualTo("account alias");
        assertThat(Sql.text(upgraded, "SELECT checksum_sha256 FROM schema_version WHERE version = 1"))
                .isEqualTo(checksumBefore)
                .isEqualTo(sha256Of(readResource(V1_RESOURCE)));
        assertThat(new StatementQueryAdapter(upgraded).findBySha256(SHA)).isEqualTo(readBefore);
        assertThat(readBefore).contains(statement);
        List<StatementLine> linesAfter = new MovementQueryAdapter(upgraded).findLines(Optional.empty(), APRIL_RANGE);
        assertThat(linesAfter).hasSize(2);
        assertThat(linesAfter.get(0).source()).isEqualTo(new SourceRef(SHA, 1, 5));
        assertThat(Sql.count(upgraded, "SELECT COUNT(*) FROM account_alias")).isZero();
        assertThat(Sql.count(upgraded,
                "SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name = 'account_alias'")).isEqualTo(1);
        assertThat(new AccountQueryAdapter(upgraded).findAliases()).isEmpty();
        AccountSummary summary = new AccountQueryAdapter(upgraded)
                .findAccount(account().id()).orElseThrow();
        assertThat(summary.alias()).isEmpty();
    }

    @Test
    void openingAnAlreadyUpgradedDatabaseAgainChangesNothing() {
        AccountStatement statement = statement(SHA, account(), APRIL, List.of(
                transaction(SHA, LocalDate.of(2026, 4, 3), "-20000.00", "Compra Tienda Ejemplo",
                        TransactionType.PURCHASE, null, 1, 5)));
        atVersionOne(statement);
        SqliteDatabase upgraded = SqliteDatabase.open(file);
        String versions = "SELECT version || '|' || checksum_sha256 || '|' || applied_at FROM schema_version"
                + " ORDER BY version";
        String tables = "SELECT name FROM sqlite_master WHERE type = 'table' ORDER BY name";
        List<String> versionsBefore = Sql.column(upgraded, versions);
        List<String> tablesBefore = Sql.column(upgraded, tables);

        SqliteDatabase.open(file);
        new Migrator(upgraded, Migrations.all()).migrate();

        assertThat(Sql.column(upgraded, versions)).isEqualTo(versionsBefore).hasSize(22);
        assertThat(Sql.column(upgraded, tables)).isEqualTo(tablesBefore);
        assertThat(new StatementQueryAdapter(upgraded).findBySha256(SHA)).contains(statement);
    }

    /**
     * A database opened by the current code, with one imported statement, and then rolled back to the V0001
     * state: no account_alias, account_link transfer_match or portfolio_position table and no schema_version row for versions 2 to 6.
     */
    private SqliteDatabase atVersionOne(AccountStatement statement) {
        SqliteDatabase database = SqliteDatabase.open(file);
        new DocumentCommandAdapter(database).saveImported(importOf(SHA, statement));
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 22);
        Sql.execute(database, "ALTER TABLE classification_rule DROP COLUMN last_day_of_month");
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 21);
        Sql.execute(database, "DROP TABLE movement_detail");
        Sql.execute(database, "DROP TABLE statement_term");
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 20);
        Sql.execute(database, "ALTER TABLE document DROP COLUMN parser_revision");
        Sql.execute(database, "ALTER TABLE document DROP COLUMN read_again_at");
        Sql.execute(database, "ALTER TABLE document DROP COLUMN read_again_count");
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 19);
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 18);
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 17);
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 16);
        Sql.execute(database, "DROP TABLE plugin_record");
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 15);
        Sql.execute(database, "DROP TABLE change_log");
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 14);
        Sql.execute(database, "DROP TABLE keybinding");
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 13);
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 12);
        Sql.execute(database, "DROP TABLE budget");
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 11);
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 10);
        Sql.execute(database, "DROP TABLE income_certificate");
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 9);
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 8);
        Sql.execute(database, "DROP TABLE tax_entry");
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 7);
        Sql.execute(database, "DROP TABLE movement_classification");
        Sql.execute(database, "DROP TABLE classification_rule");
        Sql.execute(database, "DROP TABLE category");
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 6);
        Sql.execute(database, "DROP TABLE portfolio_position");
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 5);
        Sql.execute(database, "DROP TABLE transfer_match");
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 4);
        Sql.execute(database, "DROP TABLE account_link");
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 3);
        Sql.execute(database, "DROP TABLE account_alias");
        Sql.execute(database, "DELETE FROM schema_version WHERE version = ?", 2);
        assertThat(Sql.column(database, "SELECT version FROM schema_version")).containsExactly("1");
        return database;
    }

    private static String readResource(String resource) throws IOException {
        try (InputStream in = MigrationV0002Test.class.getClassLoader().getResourceAsStream(resource)) {
            assertThat(in).as("resource %s", resource).isNotNull();
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).replace("\r\n", "\n");
        }
    }
}
