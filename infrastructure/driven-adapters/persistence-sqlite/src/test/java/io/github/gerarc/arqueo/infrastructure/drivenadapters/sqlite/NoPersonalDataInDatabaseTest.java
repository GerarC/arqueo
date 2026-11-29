package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.AT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.ACCOUNT_NUMBER;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.account;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.importOf;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.sha256Of;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.statement;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.transaction;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.importing.model.DocumentRejection;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.Sql;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Scans every value and every identifier of the database for personal data. The full account number is
 * synthetic; it may only reach the database as a hash and its last four digits.
 */
class NoPersonalDataInDatabaseTest {

    private static final String HOLDER_NAME = "Titular Ficticio Apellido";
    private static final String FILE_NAME = "extracto_900011112222.pdf";
    private static final String SHA_IMPORTED = sha256Of("synthetic statement for the privacy scan");
    private static final String SHA_REJECTED = sha256Of("synthetic rejected document for the privacy scan");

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
    void noStoredValueContainsTheFullAccountNumberTheHolderNameOrTheFileName() {
        SqliteDatabase database = seededDatabase();

        Scan scan = scan(database);

        assertThat(scan.textValues()).noneMatch(value -> value.contains(ACCOUNT_NUMBER));
        assertThat(scan.textValues()).noneMatch(value -> value.contains(HOLDER_NAME));
        assertThat(scan.textValues()).noneMatch(value -> value.contains("Ficticio"));
        assertThat(scan.textValues()).noneMatch(value -> value.contains(FILE_NAME));
        assertThat(scan.textValues()).noneMatch(value -> value.contains("extracto_"));
    }

    @Test
    void scanActuallySeesTheAllowedValuesSoItIsNotVacuous() {
        SqliteDatabase database = seededDatabase();

        Scan scan = scan(database);

        // The last four digits and the hash of the account are allowed, so they must be visible to the scan.
        assertThat(scan.textValues()).contains(account().last4(), account().numberHash());
        assertThat(scan.textValues()).contains(SHA_IMPORTED, SHA_REJECTED);
        assertThat(scan.textValues().size()).isGreaterThan(20);
    }

    @Test
    void noTableOrColumnIsNamedAfterPathsFilesOrWords() {
        Scan scan = scan(seededDatabase());

        assertThat(scan.identifiers()).isNotEmpty();
        assertThat(scan.identifiers()).noneMatch(name -> name.matches("(?i).*(path|file|word).*"));
    }

    @Test
    void rejectionParameterNamedFileNameIsNotPersisted() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);

        new DocumentCommandAdapter(database).saveRejected(new DocumentRejection(
                SHA_REJECTED, DocumentStatus.FAILED, "ROW_PARSE_FAILED", Map.of("fileName", FILE_NAME), AT));

        assertThat(scan(database).textValues()).noneMatch(value -> value.contains(FILE_NAME));
    }

    private SqliteDatabase seededDatabase() {
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        StatementPeriod march = new StatementPeriod(LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 31));
        DocumentCommandAdapter commands = new DocumentCommandAdapter(database);
        commands.saveImported(importOf(SHA_IMPORTED, statement(SHA_IMPORTED, account(), march, List.of(
                transaction(SHA_IMPORTED, LocalDate.of(2026, 3, 2), "-138000.00", "Compra Tienda Ejemplo",
                        TransactionType.PURCHASE, "362000.00", 1, 14),
                transaction(SHA_IMPORTED, LocalDate.of(2026, 3, 5), "250000.50", "Abono Nomina Ejemplo",
                        TransactionType.PAYROLL_INCOME, "612000.50", 1, 15)))));
        commands.saveRejected(new DocumentRejection(
                SHA_REJECTED, DocumentStatus.UNSUPPORTED, "NO_PARSER", Map.of(), AT));
        return database;
    }

    private record Scan(List<String> identifiers, List<String> textValues) {
    }

    private static Scan scan(SqliteDatabase database) {
        List<String> tables = Sql.column(database,
                "SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%'");
        List<String> identifiers = new ArrayList<>(tables);
        List<String> values = new ArrayList<>();
        try (Connection connection = database.connect(); Statement statement = connection.createStatement()) {
            for (String table : tables) {
                try (ResultSet rows = statement.executeQuery("SELECT * FROM \"" + table + "\"")) {
                    ResultSetMetaData metadata = rows.getMetaData();
                    for (int column = 1; column <= metadata.getColumnCount(); column++) {
                        identifiers.add(metadata.getColumnName(column));
                    }
                    while (rows.next()) {
                        for (int column = 1; column <= metadata.getColumnCount(); column++) {
                            String value = rows.getString(column);
                            if (value != null) {
                                values.add(value);
                            }
                        }
                    }
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Cannot scan the test database", e);
        }
        return new Scan(identifiers, values);
    }
}
