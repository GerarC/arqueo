package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.exception.SqliteAdapterException;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SqliteJdbiTest {

    private enum Kind { ALPHA }

    private Path directory;
    private SqliteDatabase database;

    @BeforeEach
    void newDatabase() {
        directory = newWorkingDirectory();
        database = SyntheticData.openDatabase(directory);
        database.jdbi().useHandle(handle -> handle.execute(
                "CREATE TABLE sample (id TEXT, amount TEXT, kind TEXT, count INTEGER, note TEXT, day TEXT, at TEXT, flag TEXT)"));
    }

    @AfterEach
    void removeDirectory() {
        removeWorkingDirectory(directory);
    }

    @Test
    void sqlFailureCarriesNoSqlTextAndNoBoundValueAnywhereInItsChain() {
        assertThatThrownBy(() -> database.jdbi().useHandle(handle -> handle.execute(
                "UPDATE no_such_table SET note = ? WHERE id = ?", "Titular Ficticio Apellido", "4242")))
                .isInstanceOf(SqliteAdapterException.class)
                .hasMessageContaining("error code")
                .hasCauseInstanceOf(SQLException.class)
                .satisfies(e -> {
                    StringWriter trace = new StringWriter();
                    e.printStackTrace(new PrintWriter(trace));
                    assertThat(trace.toString()).doesNotContain("Titular").doesNotContain("4242")
                            .doesNotContain("UPDATE no_such_table");
                });
    }

    @Test
    void valuesAreStoredInTheFormatOfTheApplication() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000042");
        database.jdbi().useHandle(handle -> handle.execute(
                "INSERT INTO sample (id, amount, kind, count, note, day, at, flag) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                id, new BigDecimal("1E+3"), Kind.ALPHA, 7, null, java.time.LocalDate.of(2026, 1, 31),
                java.time.Instant.parse("2026-01-31T10:15:30Z"), true));

        Map<String, Object> row = database.jdbi().withHandle(handle -> handle.select(
                "SELECT id, amount, kind, typeof(count) AS count_type, note, day, at, flag FROM sample").mapToMap().one());

        assertThat(row).containsEntry("id", "00000000-0000-0000-0000-000000000042")
                .containsEntry("amount", "1000").containsEntry("kind", "ALPHA")
                .containsEntry("count_type", "integer").containsEntry("note", null)
                .containsEntry("day", "2026-01-31").containsEntry("at", "2026-01-31T10:15:30Z")
                .containsEntry("flag", "true");
    }

    @Test
    void aFailedTransactionIsRolledBackAndNothingIsKept() {
        assertThatThrownBy(() -> database.jdbi().inTransaction(handle -> {
            handle.execute("INSERT INTO sample (id) VALUES ('a')");
            throw new IllegalStateException("boom");
        })).isInstanceOf(IllegalStateException.class);

        assertThat(rowCount()).isZero();
    }

    @Test
    void aTransactionInsideATransactionJoinsTheOuterOne() {
        assertThatThrownBy(() -> database.jdbi().inTransaction(handle -> {
            handle.inTransaction(inner -> inner.execute("INSERT INTO sample (id) VALUES ('a')"));
            throw new IllegalStateException("outer fails");
        })).isInstanceOf(IllegalStateException.class);

        assertThat(rowCount()).isZero();
    }

    private int rowCount() {
        Integer count = database.jdbi().withHandle(handle ->
                handle.select("SELECT COUNT(*) FROM sample").mapTo(Integer.class).one());
        return count;
    }
}
