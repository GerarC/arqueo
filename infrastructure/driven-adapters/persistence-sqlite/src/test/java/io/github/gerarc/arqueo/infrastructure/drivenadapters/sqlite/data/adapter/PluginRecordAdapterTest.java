package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.adapter;

import io.github.gerarc.arqueo.domain.data.model.PluginRecord;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.time.Instant;
import java.util.Map;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static org.assertj.core.api.Assertions.assertThat;

/** A plugin's own data: replaced on a second put, deleted softly, and never shared between plugins. */
class PluginRecordAdapterTest {

    private static final Instant AT = Instant.parse("2026-06-01T10:00:00Z");

    private Path directory;
    private PluginRecordAdapter adapter;

    @BeforeEach
    void newDatabase() {
        directory = newWorkingDirectory();
        adapter = new PluginRecordAdapter(SyntheticData.openDatabase(directory));
    }

    @AfterEach
    void removeDirectory() {
        removeWorkingDirectory(directory);
    }

    @Test
    void aPutReplacesTheValuesAndADeleteRemovesTheRecordFromEveryRead() {
        adapter.put(new PluginRecord("plugin-a", "notes", "n1", Map.of("text", "first")), AT);
        adapter.put(new PluginRecord("plugin-a", "notes", "n1", Map.of("text", "second", "tag", "x=y: z")), AT);

        assertThat(adapter.list("plugin-a", "notes")).singleElement()
                .satisfies(record -> assertThat(record.values()).containsEntry("text", "second")
                        .containsEntry("tag", "x=y: z"));
        assertThat(adapter.count("plugin-a")).isEqualTo(1);

        adapter.delete("plugin-a", "notes", "n1", AT);

        assertThat(adapter.list("plugin-a", "notes")).isEmpty();
        assertThat(adapter.exists("plugin-a", "notes", "n1")).isFalse();
        assertThat(adapter.count("plugin-a")).isZero();
    }

    @Test
    void aPluginNeverSeesTheRecordsOfAnother() {
        adapter.put(new PluginRecord("plugin-a", "notes", "n1", Map.of("text", "mine")), AT);
        adapter.put(new PluginRecord("plugin-b", "notes", "n1", Map.of("text", "theirs")), AT);

        assertThat(adapter.list("plugin-a", "notes")).singleElement()
                .satisfies(record -> assertThat(record.values()).containsEntry("text", "mine"));
        assertThat(adapter.list("plugin-b", "notes")).singleElement()
                .satisfies(record -> assertThat(record.values()).containsEntry("text", "theirs"));
    }
}
