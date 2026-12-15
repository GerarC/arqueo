package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.adapter;

import io.github.gerarc.arqueo.domain.data.model.ChangeOperation;
import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static org.assertj.core.api.Assertions.assertThat;

/** The change log keeps what an actor changed, newest first, and remembers what was undone. */
class ChangeLogAdapterTest {

    private Path directory;
    private ChangeLogCommandAdapter commands;
    private ChangeLogQueryAdapter queries;

    @BeforeEach
    void newDatabase() {
        directory = newWorkingDirectory();
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        commands = new ChangeLogCommandAdapter(database);
        queries = new ChangeLogQueryAdapter(database);
    }

    @AfterEach
    void removeDirectory() {
        removeWorkingDirectory(directory);
    }

    private static ChangeRecord change(String actor, String at, Map<String, String> after) {
        return new ChangeRecord(UUID.randomUUID(), Instant.parse(at), actor, "movement", "row-1",
                ChangeOperation.UPDATE, Map.of(), after, false);
    }

    @Test
    void aChangeIsKeptWithItsFieldsAndListedNewestFirstPerActor() {
        commands.record(change("plugin-a", "2031-01-01T10:00:00Z", Map.of("categoryId", "first")));
        commands.record(change("plugin-a", "2031-01-02T10:00:00Z", Map.of("categoryId", "second = with: odd\nchars")));
        commands.record(change("plugin-b", "2031-01-03T10:00:00Z", Map.of()));

        assertThat(queries.findByActor("plugin-a")).extracting(c -> c.after().get("categoryId"))
                .containsExactly("second = with: odd\nchars", "first");
        assertThat(queries.findByActor("plugin-b")).hasSize(1);
        assertThat(queries.findByActor("nobody")).isEmpty();
    }

    @Test
    void markingAChangeUndoneIsRemembered() {
        ChangeRecord change = change("plugin-a", "2031-01-01T10:00:00Z", Map.of("categoryId", "x"));
        commands.record(change);

        commands.markUndone(change.id(), Instant.parse("2031-01-05T10:00:00Z"));

        assertThat(queries.findByActor("plugin-a")).singleElement().satisfies(found -> assertThat(found.undone()).isTrue());
    }
}
