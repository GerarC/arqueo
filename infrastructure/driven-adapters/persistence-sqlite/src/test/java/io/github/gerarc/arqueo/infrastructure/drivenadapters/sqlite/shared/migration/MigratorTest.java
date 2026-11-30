package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.migration;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.sha256Of;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.exception.SqliteAdapterException;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.Sql;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MigratorTest {

    private static final String SCRIPT = "db/migration/V0001__initial_schema.sql";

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
    void freshDatabaseRecordsEveryMigrationWithItsDescriptionAndChecksum() throws IOException {
        SqliteDatabase database = SqliteDatabase.open(directory.resolve("arqueo.db"));

        assertThat(Sql.count(database, "SELECT COUNT(*) FROM schema_version")).isEqualTo(Migrations.all().size());
        assertThat(Sql.text(database, "SELECT description FROM schema_version WHERE version = ?", 1))
                .isEqualTo("initial schema");
        assertThat(Sql.text(database, "SELECT checksum_sha256 FROM schema_version WHERE version = ?", 1))
                .isEqualTo(sha256Of(readScript()));
        assertThat(Sql.text(database, "SELECT applied_at FROM schema_version WHERE version = ?", 1)).isNotBlank();
    }

    @Test
    void runningTheMigrationsAgainChangesNothing() {
        SqliteDatabase database = SqliteDatabase.open(directory.resolve("arqueo.db"));
        String query = "SELECT version || '|' || checksum_sha256 || '|' || applied_at FROM schema_version"
                + " ORDER BY version";
        List<String> before = Sql.column(database, query);

        new Migrator(database, Migrations.all()).migrate();
        SqliteDatabase.open(directory.resolve("arqueo.db"));

        assertThat(Sql.column(database, query)).isEqualTo(before);
    }

    @Test
    void changedChecksumOfAppliedMigrationFailsTheStartUpAndNamesTheVersion() {
        Path file = directory.resolve("arqueo.db");
        SqliteDatabase database = SqliteDatabase.open(file);
        Sql.execute(database, "UPDATE schema_version SET checksum_sha256 = ? WHERE version = ?", "0".repeat(64), 1);

        assertThatThrownBy(() -> new Migrator(database, Migrations.all()).migrate())
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Migration 1");
        assertThatThrownBy(() -> SqliteDatabase.open(file))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Migration 1");
    }

    @Test
    void everyNewConnectionHasForeignKeysOnAndWriteAheadLogging() throws SQLException {
        SqliteDatabase database = SqliteDatabase.open(directory.resolve("arqueo.db"));

        try (Connection connection = database.connect()) {
            assertThat(pragma(connection, "foreign_keys")).isEqualTo("1");
            assertThat(pragma(connection, "journal_mode")).isEqualToIgnoringCase("wal");
        }
    }

    @Test
    void foreignKeyViolationIsRejectedByTheSchema() {
        SqliteDatabase database = SqliteDatabase.open(directory.resolve("arqueo.db"));

        // document_issue.document_id references document(id); no such document exists.
        assertThatThrownBy(() -> Sql.execute(database,
                "INSERT INTO document_issue (id, document_id, severity, code, ordinal, created_at, updated_at)"
                        + " VALUES (?, ?, 'ERROR', 'SYNTHETIC_CODE', 0, ?, ?)",
                "11111111-1111-1111-1111-111111111111", "22222222-2222-2222-2222-222222222222",
                "2026-03-20T12:00:00Z", "2026-03-20T12:00:00Z"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void openCreatesMissingParentFolders() {
        Path file = directory.resolve("nested").resolve("deeper").resolve("arqueo.db");

        SqliteDatabase.open(file);

        assertThat(file).exists();
    }

    @Test
    void missingScriptFailsNamingTheVersion() {
        SqliteDatabase database = SqliteDatabase.open(directory.resolve("arqueo.db"));
        List<Migration> migrations = List.of(new Migration(2, "missing script", "db/migration/V0002__missing.sql"));

        assertThatThrownBy(() -> new Migrator(database, migrations).migrate())
                .isInstanceOf(SqliteAdapterException.class)
                .hasMessageContaining("version 2");
    }

    @Test
    void migrationVersionMustBeOneBased() {
        assertThatThrownBy(() -> new Migration(0, "zero", SCRIPT))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static String pragma(Connection connection, String name) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery("PRAGMA " + name)) {
            resultSet.next();
            return resultSet.getString(1);
        }
    }

    private static String readScript() throws IOException {
        try (InputStream in = MigratorTest.class.getClassLoader().getResourceAsStream(SCRIPT)) {
            if (in == null) {
                throw new IOException("Missing " + SCRIPT);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).replace("\r\n", "\n");
        }
    }
}
