package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.account.adapter;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.importOf;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.sha256Of;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.exception.SqliteAdapterException;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.Sql;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The account_link table through its adapters (V0003). Invented data: three made-up savings accounts, each with one
 * empty statement so that the accounts exist.
 */
class AccountLinkAdapterTest {

    private static final Instant FIRST_AT = Instant.parse("2026-05-01T10:00:00Z");
    private static final Instant SECOND_AT = Instant.parse("2026-05-02T10:00:00Z");
    private static final Instant THIRD_AT = Instant.parse("2026-05-03T10:00:00Z");
    private static final StatementPeriod MARCH =
            new StatementPeriod(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31));
    private static final Account FIRST = SyntheticData.account();
    private static final Account SECOND = SyntheticData.otherAccount();
    private static final Account THIRD =
            Account.identify(SyntheticData.INSTITUTION, AccountKind.SAVINGS, "900055556666");
    private static final UUID FIRST_ID = FactIds.account(FIRST);
    private static final UUID SECOND_ID = FactIds.account(SECOND);
    private static final UUID THIRD_ID = FactIds.account(THIRD);

    private Path directory;
    private SqliteDatabase database;
    private AccountCommandAdapter commands;
    private AccountQueryAdapter queries;

    @BeforeEach
    void newDatabaseWithThreeAccounts() {
        directory = newWorkingDirectory();
        database = SyntheticData.openDatabase(directory);
        DocumentCommandAdapter documents = new DocumentCommandAdapter(database);
        documents.saveImported(importOf(sha256Of("first account"), SyntheticData.statement(
                sha256Of("first account"), FIRST, MARCH, List.of())));
        documents.saveImported(importOf(sha256Of("second account"), SyntheticData.statement(
                sha256Of("second account"), SECOND, MARCH, List.of())));
        documents.saveImported(importOf(sha256Of("third account"), SyntheticData.statement(
                sha256Of("third account"), THIRD, MARCH, List.of())));
        commands = new AccountCommandAdapter(database);
        queries = new AccountQueryAdapter(database);
    }

    @AfterEach
    void removeDirectory() {
        removeWorkingDirectory(directory);
    }

    private String linkVersion(UUID accountId) {
        return Sql.text(database, "SELECT version FROM account_link WHERE account_id = '" + accountId + "'");
    }

    @Test
    void aSavedLinkIsReturnedByFindLinksAndInTheAccountSummary() {
        commands.saveLink(SECOND_ID, FIRST_ID, FIRST_AT);

        assertThat(queries.findLinks()).isEqualTo(Map.of(SECOND_ID, FIRST_ID));
        assertThat(queries.findAccount(SECOND_ID)).contains(
                new AccountSummary(SECOND_ID, SECOND, Optional.empty(), Optional.of(FIRST_ID)));
        assertThat(queries.findAccount(FIRST_ID).orElseThrow().previousAccountId()).isEmpty();
    }

    @Test
    void replacingALinkKeepsOneRowAndBumpsItsVersion() {
        commands.saveLink(SECOND_ID, FIRST_ID, FIRST_AT);

        commands.saveLink(SECOND_ID, THIRD_ID, SECOND_AT);

        assertThat(queries.findLinks()).isEqualTo(Map.of(SECOND_ID, THIRD_ID));
        assertThat(Sql.count(database, "SELECT COUNT(*) FROM account_link")).isEqualTo(1);
        assertThat(linkVersion(SECOND_ID)).isEqualTo("2");
    }

    @Test
    void removingALinkSoftDeletesTheRowAndBumpsItsVersion() {
        commands.saveLink(SECOND_ID, FIRST_ID, FIRST_AT);

        commands.removeLink(SECOND_ID, SECOND_AT);

        assertThat(queries.findLinks()).isEmpty();
        assertThat(queries.findAccount(SECOND_ID).orElseThrow().previousAccountId()).isEmpty();
        assertThat(Sql.count(database, "SELECT COUNT(*) FROM account_link WHERE deleted_at IS NOT NULL"))
                .isEqualTo(1);
        assertThat(linkVersion(SECOND_ID)).isEqualTo("2");
    }

    @Test
    void aRemovedLinkComesBackWhenSavedAgainWithItsVersionBumped() {
        commands.saveLink(SECOND_ID, FIRST_ID, FIRST_AT);
        commands.removeLink(SECOND_ID, SECOND_AT);

        commands.saveLink(SECOND_ID, FIRST_ID, THIRD_AT);

        assertThat(queries.findLinks()).isEqualTo(Map.of(SECOND_ID, FIRST_ID));
        assertThat(Sql.count(database, "SELECT COUNT(*) FROM account_link")).isEqualTo(1);
        assertThat(Sql.count(database, "SELECT COUNT(*) FROM account_link WHERE deleted_at IS NULL")).isEqualTo(1);
        assertThat(linkVersion(SECOND_ID)).isEqualTo("3");
    }

    @Test
    void removingALinkThatDoesNotExistChangesNothing() {
        commands.removeLink(SECOND_ID, SECOND_AT);

        assertThat(Sql.count(database, "SELECT COUNT(*) FROM account_link")).isZero();
        assertThat(queries.findLinks()).isEmpty();
    }

    @Test
    void aSecondActiveSuccessorOfTheSamePreviousAccountIsRejectedByTheUniqueIndex() {
        commands.saveLink(SECOND_ID, FIRST_ID, FIRST_AT);

        assertThatThrownBy(() -> commands.saveLink(THIRD_ID, FIRST_ID, SECOND_AT))
                .isInstanceOf(SqliteAdapterException.class);
        assertThat(queries.findLinks()).isEqualTo(Map.of(SECOND_ID, FIRST_ID));
    }

    @Test
    void aRemovedLinkFreesItsPreviousAccountForAnotherSuccessor() {
        commands.saveLink(SECOND_ID, FIRST_ID, FIRST_AT);
        commands.removeLink(SECOND_ID, SECOND_AT);

        commands.saveLink(THIRD_ID, FIRST_ID, THIRD_AT);

        assertThat(queries.findLinks()).isEqualTo(Map.of(THIRD_ID, FIRST_ID));
    }

    @Test
    void anAccountCannotBeItsOwnPreviousAccount() {
        assertThatThrownBy(() -> commands.saveLink(FIRST_ID, FIRST_ID, FIRST_AT))
                .isInstanceOf(SqliteAdapterException.class);
        assertThat(queries.findLinks()).isEmpty();
    }

    @Test
    void aPreviousAccountThatIsNotStoredIsRejectedByTheForeignKey() {
        UUID unknown = FactIds.account("example-unknown", "SAVINGS", "0".repeat(64));

        assertThatThrownBy(() -> commands.saveLink(SECOND_ID, unknown, FIRST_AT))
                .isInstanceOf(SqliteAdapterException.class);
        assertThat(queries.findLinks()).isEmpty();
    }
}
