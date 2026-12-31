package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.migration;

import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.adapter.AccountCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.adapter.AccountQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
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
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.*;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Upgrading a database from V0002 to V0005: the three tables account_link, transfer_match and portfolio_position
 * appear, while the earlier data and the checksums of the applied scripts stay unchanged. The V0002-state is
 * reproduced by dropping the newer tables and their schema_version rows, as MigrationV0002Test does. Every name,
 * number and amount is invented.
 */
class MigrationV0003ToV0005Test {

    private static final String V1_RESOURCE = "db/migration/V0001__initial_schema.sql";
    private static final String V2_RESOURCE = "db/migration/V0002__account_alias.sql";
    private static final String V3_RESOURCE = "db/migration/V0003__account_link.sql";
    private static final String V4_RESOURCE = "db/migration/V0004__transfer_match.sql";
    private static final String V5_RESOURCE = "db/migration/V0005__portfolio_position.sql";
    private static final String SHA = sha256Of("synthetic statement for the V0003 to V0005 upgrade");
    private static final Instant AT = Instant.parse("2026-04-30T12:00:00Z");
    private static final StatementPeriod APRIL =
            new StatementPeriod(LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 30));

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
    void upgradeFromV0002KeepsTheStatementsMovementsAliasAndChecksumsAndAddsTheThreeNewTables() throws IOException {
        AccountStatement statement = statement(SHA, account(), APRIL, List.of(
                transaction(SHA, LocalDate.of(2026, 4, 3), "-20000.00", "Compra Tienda Ejemplo",
                        TransactionType.PURCHASE, "480000.00", 1, 5),
                transaction(SHA, LocalDate.of(2026, 4, 9), "150000.00", "Abono Ejemplo",
                        TransactionType.INTERNAL_TRANSFER, null, 2, 1)));
        SqliteDatabase database = atVersionTwo(statement);
        String v1Before = Sql.text(database, "SELECT checksum_sha256 FROM schema_version WHERE version = 1");
        String v2Before = Sql.text(database, "SELECT checksum_sha256 FROM schema_version WHERE version = 2");
        List<Statement> statementsBefore = List.of(statement);

        SqliteDatabase upgraded = SqliteDatabase.open(file);

        assertThat(Sql.column(upgraded, "SELECT version FROM schema_version ORDER BY version"))
                .containsExactly("1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22");
        assertThat(Sql.column(upgraded, "SELECT description FROM schema_version WHERE version >= 3 ORDER BY version"))
                .containsExactly("account link", "transfer match", "portfolio position", "classification", "tax entry", "default rule types",
                        "cash withdrawal type", "income certificate", "rule amount and day", "budget", "savings period start", "keybinding", "change log", "plugin record", "classification origin plugin", "position cost price", "common figure names", "read again",
                        "line details and terms", "rule day range");
        assertThat(Sql.text(upgraded, "SELECT checksum_sha256 FROM schema_version WHERE version = 1"))
                .isEqualTo(v1Before)
                .isEqualTo(sha256Of(readResource(V1_RESOURCE)));
        assertThat(Sql.text(upgraded, "SELECT checksum_sha256 FROM schema_version WHERE version = 2"))
                .isEqualTo(v2Before)
                .isEqualTo(sha256Of(readResource(V2_RESOURCE)));
        assertThat(Sql.text(upgraded, "SELECT checksum_sha256 FROM schema_version WHERE version = 3"))
                .isEqualTo(sha256Of(readResource(V3_RESOURCE)));
        assertThat(Sql.text(upgraded, "SELECT checksum_sha256 FROM schema_version WHERE version = 4"))
                .isEqualTo(sha256Of(readResource(V4_RESOURCE)));
        assertThat(Sql.text(upgraded, "SELECT checksum_sha256 FROM schema_version WHERE version = 5"))
                .isEqualTo(sha256Of(readResource(V5_RESOURCE)));
        assertThat(new StatementQueryAdapter(upgraded).findBySha256(SHA)).isEqualTo(statementsBefore)
                .containsExactly(statement);
        assertThat(Sql.count(upgraded, "SELECT COUNT(*) FROM movement")).isEqualTo(2);
        assertThat(Sql.count(upgraded, "SELECT COUNT(*) FROM movement_source")).isEqualTo(2);
        assertThat(new AccountQueryAdapter(upgraded).findAliases())
                .containsValue("Ahorros ejemplo");
        AccountSummary summary = new AccountQueryAdapter(upgraded)
                .findAccount(account().id()).orElseThrow();
        assertThat(summary.alias()).contains("Ahorros ejemplo");
        assertThat(summary.previousAccountId()).isEmpty();
        for (String table : List.of("account_link", "transfer_match", "portfolio_position")) {
            assertThat(Sql.count(upgraded, "SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name = '"
                    + table + "'")).as(table).isEqualTo(1);
            assertThat(Sql.count(upgraded, "SELECT COUNT(*) FROM " + table)).as(table).isZero();
        }
    }

    @Test
    void openingAnUpgradedDatabaseAgainChangesNothing() {
        atVersionTwo(statement(SHA, account(), APRIL, List.of(
                transaction(SHA, LocalDate.of(2026, 4, 3), "-20000.00", "Compra Tienda Ejemplo",
                        TransactionType.PURCHASE, null, 1, 5))));
        SqliteDatabase upgraded = SqliteDatabase.open(file);
        String versions = "SELECT version || '|' || checksum_sha256 || '|' || applied_at FROM schema_version"
                + " ORDER BY version";
        String tables = "SELECT name FROM sqlite_master WHERE type = 'table' ORDER BY name";
        List<String> versionsBefore = Sql.column(upgraded, versions);
        List<String> tablesBefore = Sql.column(upgraded, tables);

        SqliteDatabase.open(file);

        assertThat(Sql.column(upgraded, versions)).isEqualTo(versionsBefore).hasSize(22);
        assertThat(Sql.column(upgraded, tables)).isEqualTo(tablesBefore);
    }

    /**
     * A database opened by the current code, with one imported statement and one alias, and then rolled back to the
     * V0002 state: no account_link, transfer_match or portfolio_position table and no schema_version row for 3 to 5.
     */
    private SqliteDatabase atVersionTwo(AccountStatement statement) {
        SqliteDatabase database = SqliteDatabase.open(file);
        new DocumentCommandAdapter(database).saveImported(importOf(SHA, statement));
        new AccountCommandAdapter(database).saveAlias(account().id(), "Ahorros ejemplo", AT);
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
        assertThat(Sql.column(database, "SELECT version FROM schema_version ORDER BY version"))
                .containsExactly("1", "2");
        return database;
    }

    private static String readResource(String resource) throws IOException {
        try (InputStream in = MigrationV0003ToV0005Test.class.getClassLoader().getResourceAsStream(resource)) {
            assertThat(in).as("resource %s", resource).isNotNull();
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).replace("\r\n", "\n");
        }
    }

}
