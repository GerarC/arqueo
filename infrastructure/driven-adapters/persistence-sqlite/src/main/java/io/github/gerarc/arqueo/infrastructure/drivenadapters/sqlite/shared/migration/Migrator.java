package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.migration;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.exception.SqliteAdapterException;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Applies pending migrations, each in its own transaction together with its {@code schema_version} row. A script
 * that was already applied and whose checksum changed makes the start-up fail.
 */
public final class Migrator {

    private final System.Logger log = System.getLogger(Migrator.class.getName());
    private final SqliteDatabase database;
    private final List<Migration> migrations;

    public Migrator(SqliteDatabase database, List<Migration> migrations) {
        this.database = Objects.requireNonNull(database, "database");
        this.migrations = List.copyOf(migrations);
    }

    /** Applies the pending migrations; running it again changes nothing. */
    public void migrate() {
        try (Connection connection = database.connect()) {
            Jdbc.execute(connection, "CREATE TABLE IF NOT EXISTS schema_version ("
                    + "version INTEGER PRIMARY KEY, description TEXT NOT NULL, "
                    + "checksum_sha256 TEXT NOT NULL, applied_at TEXT NOT NULL)");
            Map<Integer, String> applied = new HashMap<>();
            Jdbc.query(connection, "SELECT version, checksum_sha256 FROM schema_version",
                    rs -> applied.put(rs.getInt(1), rs.getString(2)));
            log.log(System.Logger.Level.INFO, "Schema versions found: {0}", applied.size());
            for (Migration migration : migrations) {
                String script = read(migration);
                String checksum = sha256(script);
                String previous = applied.get(migration.version());
                if (previous == null) {
                    apply(connection, migration, script, checksum);
                    log.log(System.Logger.Level.INFO, "Migration applied: version {0}", migration.version());
                } else if (!previous.equals(checksum)) {
                    log.log(System.Logger.Level.ERROR, "Migration {0} checksum mismatch", migration.version());
                    throw new IllegalStateException("Migration " + migration.version()
                            + " was applied with a different script (checksum mismatch)");
                }
            }
        } catch (SQLException e) {
            log.log(System.Logger.Level.ERROR, "Migration failed: SQLState {0}", e.getSQLState());
            throw Jdbc.failure(e);
        }
    }

    private void apply(Connection connection, Migration migration, String script, String checksum) {
        Jdbc.inTransaction(connection, () -> {
            try (Statement statement = connection.createStatement()) {
                for (String sql : split(script)) {
                    statement.addBatch(sql);
                }
                statement.executeBatch();
            }
            Jdbc.execute(connection,
                    "INSERT INTO schema_version (version, description, checksum_sha256, applied_at)"
                            + " VALUES (?, ?, ?, ?)",
                    migration.version(), migration.description(), checksum, Instant.now().toString());
            return null;
        });
    }

    /** Splits a script on a semicolon at the end of a line; full-line comments are dropped; no triggers. */
    static List<String> split(String script) {
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String line : script.split("\n", -1)) {
            String trimmed = line.strip();
            if (trimmed.startsWith("--")) {
                continue;
            }
            current.append(line).append('\n');
            if (trimmed.endsWith(";")) {
                statements.add(current.toString().strip());
                current.setLength(0);
            }
        }
        if (!current.toString().isBlank()) {
            statements.add(current.toString().strip());
        }
        return statements;
    }

    private static String read(Migration migration) {
        try (InputStream in = Migrations.class.getClassLoader().getResourceAsStream(migration.resource())) {
            if (in == null) {
                throw new SqliteAdapterException("Missing migration resource for version " + migration.version());
            }
            // Line endings are normalised so the checksum does not depend on the checkout settings.
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).replace("\r\n", "\n");
        } catch (IOException e) {
            throw new SqliteAdapterException("Cannot read migration " + migration.version(), e);
        }
    }

    private static String sha256(String text) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is required by the Java platform", e);
        }
    }
}
