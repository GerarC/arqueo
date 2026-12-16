package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.adapter;

import io.github.gerarc.arqueo.domain.data.model.PluginRecord;
import io.github.gerarc.arqueo.domain.data.spi.PluginRecordCommandPort;
import io.github.gerarc.arqueo.domain.data.spi.PluginRecordQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.repository.PluginRecordRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** SQLite implementation of the ports of the data plugins keep for themselves. One handle per call. */
public final class PluginRecordAdapter implements PluginRecordCommandPort, PluginRecordQueryPort {

    private final SqliteDatabase database;

    public PluginRecordAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public void put(PluginRecord record, Instant at) {
        database.jdbi().useHandle(handle -> new PluginRecordRepository(handle).put(record, at));
    }

    @Override
    public void delete(String pluginId, String collection, String id, Instant at) {
        database.jdbi().useHandle(handle -> new PluginRecordRepository(handle).delete(pluginId, collection, id, at));
    }

    @Override
    public List<PluginRecord> list(String pluginId, String collection) {
        return database.jdbi().withHandle(handle -> new PluginRecordRepository(handle).list(pluginId, collection));
    }

    @Override
    public int count(String pluginId) {
        return database.jdbi().withHandle(handle -> new PluginRecordRepository(handle).count(pluginId));
    }

    @Override
    public boolean exists(String pluginId, String collection, String id) {
        return database.jdbi().withHandle(handle -> new PluginRecordRepository(handle).exists(pluginId, collection, id));
    }
}
