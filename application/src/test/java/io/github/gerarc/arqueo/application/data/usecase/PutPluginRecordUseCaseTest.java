package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.PluginRecord;
import io.github.gerarc.arqueo.domain.data.spi.PluginRecordCommandPort;
import io.github.gerarc.arqueo.domain.data.spi.PluginRecordQueryPort;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PutPluginRecordUseCaseTest {

    private final List<PluginRecord> stored = new ArrayList<>();
    private int count;
    private boolean exists;

    private final PluginRecordCommandPort commands = new PluginRecordCommandPort() {
        @Override
        public void put(PluginRecord record, Instant at) {
            stored.add(record);
        }

        @Override
        public void delete(String pluginId, String collection, String id, Instant at) {
        }
    };
    private final PluginRecordQueryPort queries = new PluginRecordQueryPort() {
        @Override
        public List<PluginRecord> list(String pluginId, String collection) {
            return List.of();
        }

        @Override
        public int count(String pluginId) {
            return count;
        }

        @Override
        public boolean exists(String pluginId, String collection, String id) {
            return exists;
        }
    };
    private final PutPluginRecordUseCase put = new PutPluginRecordUseCase(commands, queries,
            () -> Instant.parse("2026-06-01T10:00:00Z"));

    @Test
    void aValidRecordIsStored() {
        put.putPluginRecord(new PluginRecord("plugin-a", "notes", "n1", Map.of("text", "hello")));

        assertThat(stored).hasSize(1);
    }

    @Test
    void badNamesAndHugeValuesAreRefused() {
        assertThatThrownBy(() -> put.putPluginRecord(new PluginRecord("plugin-a", "bad name!", "n1", Map.of())))
                .isInstanceOf(DataQueryException.class);
        assertThatThrownBy(() -> put.putPluginRecord(
                new PluginRecord("plugin-a", "notes", "n1", Map.of("text", "x".repeat(10_001)))))
                .isInstanceOf(DataQueryException.class);
        assertThat(stored).isEmpty();
    }

    @Test
    void aPluginOverItsQuotaCanStillUpdateButNotCreate() {
        count = 10_000;

        assertThatThrownBy(() -> put.putPluginRecord(new PluginRecord("plugin-a", "notes", "new", Map.of())))
                .isInstanceOf(DataQueryException.class);

        exists = true;
        put.putPluginRecord(new PluginRecord("plugin-a", "notes", "old", Map.of("text", "changed")));
        assertThat(stored).hasSize(1);
    }
}
