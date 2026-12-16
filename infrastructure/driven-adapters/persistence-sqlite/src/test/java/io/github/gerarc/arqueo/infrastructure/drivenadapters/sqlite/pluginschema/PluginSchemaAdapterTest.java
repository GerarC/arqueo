package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.pluginschema;

import io.github.gerarc.arqueo.domain.storage.model.SchemaMigration;
import io.github.gerarc.arqueo.domain.storage.spi.PluginDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.pluginschema.adapter.PluginSchemaAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PluginSchemaAdapterTest {

    private static final SchemaMigration CREATE =
            new SchemaMigration(1, "notes", "CREATE TABLE note (id INTEGER PRIMARY KEY, text TEXT NOT NULL);");
    private static final SchemaMigration ADD_COLUMN =
            new SchemaMigration(2, "pinned", "ALTER TABLE note ADD COLUMN pinned INTEGER NOT NULL DEFAULT 0;");

    private Path dir;
    private SqliteDatabase application;
    private PluginSchemaAdapter schemas;

    @BeforeEach
    void openApplicationDatabase() {
        dir = SyntheticData.newWorkingDirectory();
        application = SqliteDatabase.open(dir.resolve("arqueo.db"));
        schemas = new PluginSchemaAdapter(application, dir.resolve("schemas"), dir.resolve("backups"));
    }

    @AfterEach
    void removeFolder() {
        SyntheticData.removeWorkingDirectory(dir);
    }

    @Test
    void migrationsCreateThePrivateTablesInTheOwnFileAndRunOnlyOnce() {
        PluginDatabase db = schemas.open("notes-plugin", List.of(CREATE, ADD_COLUMN), false);
        db.execute("INSERT INTO note (text) VALUES (?)", "hello");

        PluginDatabase again = schemas.open("notes-plugin", List.of(CREATE, ADD_COLUMN), false);

        assertThat(again.query("SELECT text, pinned FROM note")).singleElement()
                .satisfies(row -> assertThat(row).containsEntry("text", "hello").containsEntry("pinned", 0));
        assertThat(Files.exists(dir.resolve("schemas").resolve("notes-plugin.db"))).isTrue();
        // The application database did not get the plugin's table.
        assertThat(SqliteDatabaseTables.names(application)).doesNotContain("note");
    }

    @Test
    void aReleasedMigrationThatChangedIsRejected() {
        schemas.open("notes-plugin", List.of(CREATE), false);

        assertThatThrownBy(() -> schemas.open("notes-plugin",
                List.of(new SchemaMigration(1, "notes", "CREATE TABLE note (id INTEGER PRIMARY KEY);")), false))
                .hasMessageContaining("checksum mismatch");
    }

    @Test
    void twoPluginsCannotSeeEachOthersTables() {
        schemas.open("notes-plugin", List.of(CREATE), false);
        PluginDatabase other = schemas.open("other-plugin", List.of(), false);

        assertThatThrownBy(() -> other.query("SELECT * FROM note")).isInstanceOf(RuntimeException.class);
    }

    @Test
    void withoutAskingForTheApplicationDataItIsNotVisible() {
        PluginDatabase db = schemas.open("notes-plugin", List.of(CREATE), false);

        assertThatThrownBy(() -> db.query("SELECT * FROM app.schema_version")).isInstanceOf(RuntimeException.class);
    }

    @Test
    void applicationDataIsReadableButNeverWritable() {
        PluginDatabase db = schemas.open("notes-plugin", List.of(CREATE), true);

        assertThat(db.query("SELECT COUNT(*) AS n FROM app.schema_version").getFirst().get("n")).isNotNull();
        assertThatThrownBy(() -> db.execute("DELETE FROM app.schema_version")).isInstanceOf(RuntimeException.class);
        assertThatThrownBy(() -> db.execute("CREATE TABLE app.sneaky (x INTEGER)")).isInstanceOf(RuntimeException.class);
        assertThat(SqliteDatabaseTables.names(application)).doesNotContain("sneaky");
    }

    @Test
    void joinsBetweenOwnAndApplicationTablesWork() {
        PluginDatabase db = schemas.open("notes-plugin", List.of(CREATE), true);
        db.execute("INSERT INTO note (id, text) VALUES (1, 'x')");

        // Version 1 of the application schema exists, so the row of the plugin joins with it.
        assertThat(db.query("SELECT n.text FROM note n JOIN app.schema_version v ON v.version = n.id"))
                .singleElement().satisfies(row -> assertThat(row).containsEntry("text", "x"));
    }

    @Test
    void aFailedTransactionRollsEverythingBack() {
        PluginDatabase db = schemas.open("notes-plugin", List.of(CREATE), false);

        assertThatThrownBy(() -> db.transaction(() -> {
            db.execute("INSERT INTO note (text) VALUES ('kept?')");
            throw new IllegalStateException("boom");
        })).isInstanceOf(IllegalStateException.class);

        assertThat(db.query("SELECT * FROM note")).isEmpty();
    }

    @Test
    void droppingKeepsACopyAndRemovesTheFile() throws Exception {
        PluginDatabase db = schemas.open("notes-plugin", List.of(CREATE), false);
        db.execute("INSERT INTO note (text) VALUES ('keep a copy')");

        schemas.drop("notes-plugin");

        assertThat(Files.exists(dir.resolve("schemas").resolve("notes-plugin.db"))).isFalse();
        try (var copies = Files.list(dir.resolve("backups"))) {
            assertThat(copies.filter(p -> p.getFileName().toString().startsWith("notes-plugin-")).count()).isEqualTo(1);
        }
    }

    @Test
    void aPluginIdThatIsNotASafeNameIsRejected() {
        assertThatThrownBy(() -> schemas.open("../escape", List.of(), false)).isInstanceOf(IllegalArgumentException.class);
    }
}
