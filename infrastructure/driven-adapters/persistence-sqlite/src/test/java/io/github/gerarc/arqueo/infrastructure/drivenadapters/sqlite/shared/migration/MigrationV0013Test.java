package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.migration;

import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.Sql;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.sha256Of;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * V0013 moves the start of Bancolombia savings periods that were stored as the previous closing date and drops the
 * overlap warnings that came from that shared day. Invented data: the statement is made to look like the old import.
 */
class MigrationV0013Test {

    private static final String SHA = sha256Of("migration 13");
    private Path directory;
    private SqliteDatabase database;

    @BeforeEach
    void importAStatementStoredTheOldWay() {
        directory = newWorkingDirectory();
        database = SqliteDatabase.open(directory.resolve("arqueo.db"));
        List<Transaction> transactions = List.of(SyntheticData.transaction(SHA, LocalDate.of(2031, 4, 2), "-1000.00",
                "Compra Ejemplo", TransactionType.UNCLASSIFIED, null, 2, 3));
        new DocumentCommandAdapter(database).saveImported(SyntheticData.importOf(SHA, SyntheticData.statement(SHA,
                SyntheticData.account(), new StatementPeriod(LocalDate.of(2031, 3, 31), LocalDate.of(2031, 6, 30)),
                transactions)));
        Sql.execute(database, "UPDATE statement SET parser_id = 'bancolombia-savings'");
        String document = Sql.text(database, "SELECT document_id FROM statement");
        Sql.execute(database, "INSERT INTO document_issue (id, document_id, severity, code, ordinal, created_at,"
                + " updated_at) VALUES ('issue-1', ?, 'WARNING', 'OVERLAP_MISMATCH', 0, 'x', 'x')", document);
        Sql.execute(database, "INSERT INTO document_issue_param (issue_id, key, value) VALUES ('issue-1', 'from',"
                + " '2031-03-31')");
        Sql.execute(database, "INSERT INTO document_issue_param (issue_id, key, value) VALUES ('issue-1', 'to',"
                + " '2031-03-31')");
    }

    @AfterEach
    void removeDirectory() {
        removeWorkingDirectory(directory);
    }

    private void runMigration() {
        try (var stream = MigrationV0013Test.class.getResourceAsStream("/db/migration/V0013__savings_period_start.sql")) {
            String sql = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            for (String statement : sql.replaceAll("(?m)^--.*$", "").split(";")) {
                if (!statement.isBlank()) {
                    Sql.execute(database, statement.trim());
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Test
    void aStartThatIsTheLastDayOfAMonthMovesToTheNextDayAndTheSingleDayWarningIsDropped() {
        runMigration();

        assertThat(Sql.text(database, "SELECT period_from FROM statement")).isEqualTo("2031-04-01");
        assertThat(Sql.count(database, "SELECT count(*) FROM document_issue WHERE deleted_at IS NULL")).isZero();
    }

    @Test
    void runningItAgainChangesNothingAndAStartOnTheFirstOfAMonthIsKept() {
        runMigration();
        long version = Long.parseLong(Sql.text(database, "SELECT version FROM statement"));

        runMigration();

        assertThat(Sql.text(database, "SELECT period_from FROM statement")).isEqualTo("2031-04-01");
        assertThat(Long.parseLong(Sql.text(database, "SELECT version FROM statement"))).isEqualTo(version);
    }

    @Test
    void otherParsersAndWarningsOfMoreThanOneDayAreLeftAlone() {
        Sql.execute(database, "UPDATE statement SET parser_id = 'nu-account'");
        Sql.execute(database, "UPDATE document_issue_param SET value = '2031-04-02' WHERE key = 'to'");

        runMigration();

        assertThat(Sql.text(database, "SELECT period_from FROM statement")).isEqualTo("2031-03-31");
        assertThat(Sql.count(database, "SELECT count(*) FROM document_issue WHERE deleted_at IS NULL")).isEqualTo(1);
    }
}
