package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.adapter;

import io.github.gerarc.arqueo.domain.data.model.PluginRecord;
import io.github.gerarc.arqueo.domain.data.spi.PluginRecordCommandPort;
import io.github.gerarc.arqueo.domain.data.spi.PluginRecordQueryPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.repository.PluginRecordRepository;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** SQLite implementation of the ports of the data plugins keep for themselves. One connection per call. */
public final class PluginRecordAdapter implements PluginRecordCommandPort, PluginRecordQueryPort {

    private final SqliteDatabase database;

    public PluginRecordAdapter(SqliteDatabase database) {
        this.database = Objects.requireNonNull(database, "database");
    }

    @Override
    public void put(PluginRecord record, Instant at) {
        try (Connection connection = database.connect()) {
            new PluginRecordRepository(connection).put(record, at);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public void delete(String pluginId, String collection, String id, Instant at) {
        try (Connection connection = database.connect()) {
            new PluginRecordRepository(connection).delete(pluginId, collection, id, at);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public List<PluginRecord> list(String pluginId, String collection) {
        try (Connection connection = database.connect()) {
            return new PluginRecordRepository(connection).list(pluginId, collection);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public int count(String pluginId) {
        try (Connection connection = database.connect()) {
            return new PluginRecordRepository(connection).count(pluginId);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }

    @Override
    public boolean exists(String pluginId, String collection, String id) {
        try (Connection connection = database.connect()) {
            return new PluginRecordRepository(connection).exists(pluginId, collection, id);
        } catch (SQLException e) {
            throw Jdbc.failure(e);
        }
    }
}
