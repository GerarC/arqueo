package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.repository;

import io.github.gerarc.arqueo.domain.data.model.PluginRecord;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.Jdbc;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.sql.Connection;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/** SQL of the {@code plugin_record} table. */
public final class PluginRecordRepository {

    private final Connection connection;

    public PluginRecordRepository(Connection connection) {
        this.connection = connection;
    }

    public void put(PluginRecord record, Instant at) {
        String now = at.toString();
        // A record that was deleted comes back as a new one.
        Jdbc.execute(connection,
                "INSERT INTO plugin_record (plugin_id, collection, record_id, field_values, created_at, updated_at, version)"
                        + " VALUES (?, ?, ?, ?, ?, ?, 1) ON CONFLICT (plugin_id, collection, record_id) DO UPDATE SET"
                        + " field_values = excluded.field_values, updated_at = excluded.updated_at,"
                        + " version = plugin_record.version + 1, deleted_at = NULL",
                record.pluginId(), record.collection(), record.id(), write(record.values()), now, now);
    }

    public void delete(String pluginId, String collection, String id, Instant at) {
        Jdbc.update(connection,
                "UPDATE plugin_record SET deleted_at = ?, updated_at = ?, version = version + 1"
                        + " WHERE plugin_id = ? AND collection = ? AND record_id = ? AND deleted_at IS NULL",
                at.toString(), at.toString(), pluginId, collection, id);
    }

    public List<PluginRecord> list(String pluginId, String collection) {
        return Jdbc.query(connection,
                "SELECT plugin_id, collection, record_id, field_values FROM plugin_record"
                        + " WHERE plugin_id = ? AND collection = ? AND deleted_at IS NULL ORDER BY record_id",
                rs -> new PluginRecord(rs.getString(1), rs.getString(2), rs.getString(3), read(rs.getString(4))),
                pluginId, collection);
    }

    public int count(String pluginId) {
        return Jdbc.query(connection,
                "SELECT COUNT(*) FROM plugin_record WHERE plugin_id = ? AND deleted_at IS NULL", rs -> rs.getInt(1),
                pluginId).getFirst();
    }

    public boolean exists(String pluginId, String collection, String id) {
        return !Jdbc.query(connection,
                "SELECT 1 FROM plugin_record WHERE plugin_id = ? AND collection = ? AND record_id = ?"
                        + " AND deleted_at IS NULL", rs -> 1, pluginId, collection, id).isEmpty();
    }

    private static String write(Map<String, String> values) {
        Properties properties = new Properties();
        properties.putAll(values);
        StringWriter out = new StringWriter();
        try {
            properties.store(out, null);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return out.toString();
    }

    private static Map<String, String> read(String text) {
        Properties properties = new Properties();
        try {
            properties.load(new StringReader(text));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Map<String, String> values = new HashMap<>();
        properties.forEach((key, value) -> values.put(key.toString(), value.toString()));
        return values;
    }
}
