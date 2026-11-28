package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.demo;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * Seeds throwaway databases under the module build folder and reads them back with plain SQL, so the test does not
 * depend on the read side. Every value is invented by the seeder.
 */
class DemoDataSeederTest {

    private static final Instant FIXED_NOW = Instant.parse("2026-11-28T00:00:00Z");
    private static final Path ROOT = Path.of("build", "tmp", "demo-seeder-test");

    private final List<Path> folders = new ArrayList<>();

    @AfterEach
    void removeTheDatabases() {
        for (Path folder : folders) {
            try (Stream<Path> paths = Files.walk(folder)) {
                paths.sorted((a, b) -> b.compareTo(a)).forEach(path -> path.toFile().delete());
            } catch (IOException ignored) {
                // Best effort: the build folder is cleaned by Gradle eventually.
            }
        }
    }

    private Path seededDatabase() throws IOException {
        Path folder = ROOT.resolve(UUID.randomUUID().toString());
        Files.createDirectories(folder);
        folders.add(folder);
        Path file = folder.resolve("demo.db");
        new DemoDataSeeder(new DocumentCommandAdapter(SqliteDatabase.open(file)), () -> FIXED_NOW).seed();
        return file;
    }

    @Test
    void demoHasAtLeastThreeAccountsFromTheInventedInstitutionsOnly() throws Exception {
        Path file = seededDatabase();

        Set<String> accounts = values(file, "SELECT institution_code || ':' || last4 FROM account");

        assertThat(accounts).containsExactlyInAnyOrder("bancolombia:2211", "bancolombia:4455", "nu:9877");
    }

    @Test
    void demoCoversAtLeastThreeYears() throws Exception {
        Path file = seededDatabase();

        Set<String> years = new TreeSet<>();
        values(file, "SELECT period_from FROM statement").forEach(date -> years.add(date.substring(0, 4)));
        values(file, "SELECT period_to FROM statement").forEach(date -> years.add(date.substring(0, 4)));

        assertThat(years).containsExactlyInAnyOrder("2024", "2025", "2026");
    }

    @Test
    void statementsCrossTheEndOfAYear() throws Exception {
        Path file = seededDatabase();

        List<String> crossing = values(file, "SELECT period_from || '|' || period_to FROM statement").stream()
                .filter(period -> !period.substring(0, 4).equals(period.substring(11, 15)))
                .toList();

        // Account A has a statement from 2024-12-15 to 2025-01-14; account C has one from 2025-11-01 to 2026-01-31.
        assertThat(crossing).contains("2024-12-15|2025-01-14").hasSize(2);
    }

    @Test
    void everyStatementIsReconciledOrUnverifiableAsDesigned() throws Exception {
        Path file = seededDatabase();

        Set<String> outcomes = values(file, "SELECT DISTINCT reconciliation FROM statement");

        assertThat(outcomes).isSubsetOf(ReconciliationStatus.RECONCILED.name(), ReconciliationStatus.UNVERIFIABLE.name());
        assertThat(outcomes).contains(ReconciliationStatus.RECONCILED.name(), ReconciliationStatus.UNVERIFIABLE.name());
    }

    @Test
    void demoHasSeventeenStatementsWithTheirMovements() throws Exception {
        Path file = seededDatabase();

        assertThat(count(file, "SELECT COUNT(*) FROM statement")).isEqualTo(17);
        assertThat(count(file, "SELECT COUNT(*) FROM movement")).isPositive();
    }

    @Test
    void demoHasAFailedAndAnUnsupportedRejection() throws Exception {
        Path file = seededDatabase();

        Set<String> rejected = values(file, "SELECT status FROM document WHERE status <> 'IMPORTED'");

        assertThat(rejected).containsExactlyInAnyOrder("FAILED", "UNSUPPORTED");
    }

    @Test
    void seedingTwiceGivesTheSameDataAndTheSameCounts() throws Exception {
        Path first = seededDatabase();
        Path second = seededDatabase();
        String summary = "SELECT institution_code || ':' || last4 FROM account";
        String periods = "SELECT period_from || '|' || period_to || '|' || reconciliation FROM statement";
        String documents = "SELECT status FROM document";

        assertThat(values(second, summary)).isEqualTo(values(first, summary));
        assertThat(values(second, periods)).isEqualTo(values(first, periods));
        assertThat(count(second, "SELECT COUNT(*) FROM movement"))
                .isEqualTo(count(first, "SELECT COUNT(*) FROM movement"));
        assertThat(values(second, documents)).isEqualTo(values(first, documents));
    }

    private static Set<String> values(Path file, String sql) throws SQLException {
        Set<String> result = new TreeSet<>();
        try (Connection connection = connect(file); Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery(sql)) {
            while (rows.next()) {
                result.add(rows.getString(1));
            }
        }
        return result;
    }

    private static long count(Path file, String sql) throws SQLException {
        try (Connection connection = connect(file); Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery(sql)) {
            rows.next();
            return rows.getLong(1);
        }
    }

    private static Connection connect(Path file) throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + file.toAbsolutePath());
    }
}
