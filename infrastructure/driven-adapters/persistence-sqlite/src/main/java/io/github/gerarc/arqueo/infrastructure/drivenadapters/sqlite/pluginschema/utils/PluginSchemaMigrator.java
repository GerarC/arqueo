package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.pluginschema.utils;

import io.github.gerarc.arqueo.domain.storage.model.SchemaMigration;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.migration.Migrator;

import org.jdbi.v3.core.Handle;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

/** Applies the pending migrations of one plugin to its own file; a released script that changed fails the call. */
public final class PluginSchemaMigrator {

    private PluginSchemaMigrator() {
    }

    public static void migrate(SqliteDatabase database, List<SchemaMigration> migrations) {
        database.jdbi().useHandle(handle -> {
            handle.execute("CREATE TABLE IF NOT EXISTS schema_version ("
                    + "version INTEGER PRIMARY KEY, description TEXT NOT NULL, "
                    + "checksum_sha256 TEXT NOT NULL, applied_at TEXT NOT NULL)");
            Map<Integer, String> applied = new HashMap<>();
            handle.select("SELECT version, checksum_sha256 FROM schema_version")
                    .map((rs, ctx) -> applied.put(rs.getInt(1), rs.getString(2))).list();
            for (SchemaMigration migration : migrations.stream()
                    .sorted((a, b) -> Integer.compare(a.version(), b.version())).toList()) {
                String script = migration.sql().replace("\r\n", "\n");
                String checksum = sha256(script);
                String previous = applied.get(migration.version());
                if (previous == null) {
                    apply(handle, migration, script, checksum);
                } else if (!previous.equals(checksum)) {
                    throw new IllegalStateException("Migration " + migration.version()
                            + " was applied with a different script (checksum mismatch)");
                }
            }
        });
    }

    private static void apply(Handle handle, SchemaMigration migration, String script, String checksum) {
        handle.inTransaction(inner -> {
            for (String sql : Migrator.split(script)) {
                handle.execute(sql);
            }
            handle.execute(
                    "INSERT INTO schema_version (version, description, checksum_sha256, applied_at) VALUES (?, ?, ?, ?)",
                    migration.version(), migration.description(), checksum, Instant.now().toString());
            return null;
        });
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
