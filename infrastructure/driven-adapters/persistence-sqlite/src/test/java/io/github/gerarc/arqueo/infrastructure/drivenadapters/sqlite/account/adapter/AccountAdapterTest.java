package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.adapter;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.account;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.importOf;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.otherAccount;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.sha256Of;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.statement;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.transaction;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.Sql;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The account alias adapters (V0002). The account itself is stored by a synthetic imported statement. Every
 * name, number and amount is invented.
 */
class AccountAdapterTest {

    private static final String SHA = sha256Of("synthetic statement for alias tests");
    private static final StatementPeriod MAY =
            new StatementPeriod(LocalDate.of(2026, 5, 1), LocalDate.of(2026, 5, 31));
    private static final String ALIAS = "Ahorros Ejemplo";
    private static final Instant LATER = Instant.parse("2026-06-10T09:30:00Z");
    private static final Instant EVEN_LATER = Instant.parse("2026-07-01T18:00:00Z");

    private Path directory;
    private SqliteDatabase database;
    private AccountCommandAdapter commands;
    private AccountQueryAdapter queries;
    private UUID accountId;

    @BeforeEach
    void newDatabaseWithOneAccount() {
        directory = newWorkingDirectory();
        database = SyntheticData.openDatabase(directory);
        new DocumentCommandAdapter(database).saveImported(importOf(SHA, statement(SHA, account(), MAY, List.of(
                transaction(SHA, LocalDate.of(2026, 5, 4), "-15000.00", "Compra Tienda Ejemplo",
                        TransactionType.PURCHASE, null, 1, 1)))));
        commands = new AccountCommandAdapter(database);
        queries = new AccountQueryAdapter(database);
        accountId = FactIds.account(account());
    }

    @AfterEach
    void removeDirectory() {
        removeWorkingDirectory(directory);
    }

    @Test
    void savedAliasIsReturnedByFindAliasesAndFindAccount() {
        commands.saveAlias(accountId, ALIAS, LATER);

        assertThat(queries.findAliases()).containsEntry(accountId, ALIAS);
        Optional<AccountSummary> summary = queries.findAccount(accountId);
        assertThat(summary).isPresent();
        assertThat(summary.get().accountId()).isEqualTo(accountId);
        assertThat(summary.get().alias()).contains(ALIAS);
        assertThat(summary.get().account()).isEqualTo(account());
    }

    @Test
    void accountWithoutAliasHasNoAliasInItsSummary() {
        assertThat(queries.findAliases()).doesNotContainKey(accountId);
        assertThat(queries.findAccount(accountId)).isPresent();
        assertThat(queries.findAccount(accountId).orElseThrow().alias()).isEmpty();
    }

    @Test
    void updatingTheAliasBumpsVersionAndUpdatedAt() {
        commands.saveAlias(accountId, ALIAS, LATER);
        commands.saveAlias(accountId, "Cuenta Ejemplo Nueva", EVEN_LATER);

        assertThat(queries.findAliases()).containsEntry(accountId, "Cuenta Ejemplo Nueva");
        assertThat(Sql.text(database, "SELECT version FROM account_alias WHERE account_id = ?", accountId.toString()))
                .isEqualTo("2");
        assertThat(Sql.text(database, "SELECT updated_at FROM account_alias WHERE account_id = ?",
                accountId.toString())).isEqualTo(EVEN_LATER.toString());
        assertThat(Sql.text(database, "SELECT created_at FROM account_alias WHERE account_id = ?",
                accountId.toString())).isEqualTo(LATER.toString());
    }

    @Test
    void removingTheAliasSoftDeletesItAndHidesIt() {
        commands.saveAlias(accountId, ALIAS, LATER);

        commands.removeAlias(accountId, EVEN_LATER);

        assertThat(Sql.text(database, "SELECT deleted_at FROM account_alias WHERE account_id = ?",
                accountId.toString())).isEqualTo(EVEN_LATER.toString());
        assertThat(Sql.text(database, "SELECT version FROM account_alias WHERE account_id = ?",
                accountId.toString())).isEqualTo("2");
        assertThat(queries.findAliases()).doesNotContainKey(accountId);
        assertThat(queries.findAccount(accountId).orElseThrow().alias()).isEmpty();
    }

    @Test
    void savingAgainAfterRemovalRevivesTheSameRowWithAHigherVersion() {
        commands.saveAlias(accountId, ALIAS, LATER);
        commands.removeAlias(accountId, EVEN_LATER);

        commands.saveAlias(accountId, "Ahorros Ejemplo Dos", EVEN_LATER);

        assertThat(Sql.count(database, "SELECT COUNT(*) FROM account_alias WHERE account_id = ?",
                accountId.toString())).isEqualTo(1);
        assertThat(Sql.text(database, "SELECT deleted_at FROM account_alias WHERE account_id = ?",
                accountId.toString())).isNull();
        assertThat(Sql.text(database, "SELECT version FROM account_alias WHERE account_id = ?",
                accountId.toString())).isEqualTo("3");
        assertThat(queries.findAliases()).containsEntry(accountId, "Ahorros Ejemplo Dos");
    }

    @Test
    void removingAnAliasOfAnAccountWithoutOneChangesNothing() {
        commands.removeAlias(accountId, LATER);

        assertThat(Sql.count(database, "SELECT COUNT(*) FROM account_alias")).isZero();
        assertThat(queries.findAliases()).isEmpty();
    }

    @Test
    void accountExistsIsTrueForALiveAccountAndFalseForAnUnknownOne() {
        assertThat(commands.accountExists(accountId)).isTrue();
        assertThat(commands.accountExists(FactIds.account(otherAccount()))).isFalse();
    }

    @Test
    void accountExistsIsFalseWhenTheAccountIsSoftDeleted() {
        Sql.execute(database, "UPDATE account SET deleted_at = ? WHERE id = ?",
                "2026-07-02T00:00:00Z", accountId.toString());

        assertThat(commands.accountExists(accountId)).isFalse();
        assertThat(queries.findAccount(accountId)).isEmpty();
    }

    @Test
    void aliasLongerThanSixtyCharactersIsRejectedByTheDatabaseWhenTheCheckIsBypassed() {
        String tooLong = "A".repeat(61);

        assertThatThrownBy(() -> Sql.execute(database,
                "INSERT INTO account_alias (account_id, alias, created_at, updated_at, version)"
                        + " VALUES (?, ?, ?, ?, 1)",
                accountId.toString(), tooLong, LATER.toString(), LATER.toString()))
                .isInstanceOf(IllegalStateException.class);
        assertThat(Sql.count(database, "SELECT COUNT(*) FROM account_alias")).isZero();
    }

    @Test
    void aliasOfExactlySixtyCharactersIsAccepted() {
        String sixty = "B".repeat(60);

        commands.saveAlias(accountId, sixty, LATER);

        assertThat(queries.findAliases()).containsEntry(accountId, sixty);
    }

    @Test
    void emptyAliasIsRejectedByTheDatabaseWhenTheCheckIsBypassed() {
        assertThatThrownBy(() -> Sql.execute(database,
                "INSERT INTO account_alias (account_id, alias, created_at, updated_at, version)"
                        + " VALUES (?, ?, ?, ?, 1)",
                accountId.toString(), "", LATER.toString(), LATER.toString()))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void aliasTextIsStoredOnlyInTheAliasTable() {
        commands.saveAlias(accountId, ALIAS, LATER);

        List<String> tables = Sql.column(database,
                "SELECT name FROM sqlite_master WHERE type = 'table' AND name <> 'account_alias'");
        for (String table : tables) {
            List<String> columns = Sql.column(database, "SELECT name FROM pragma_table_info('" + table + "')");
            for (String column : columns) {
                assertThat(Sql.count(database,
                        "SELECT COUNT(*) FROM \"" + table + "\" WHERE \"" + column + "\" = ?", ALIAS))
                        .as("alias found in %s.%s", table, column)
                        .isZero();
            }
        }
        assertThat(Sql.count(database, "SELECT COUNT(*) FROM account_alias WHERE alias = ?", ALIAS)).isEqualTo(1);
    }
}
