package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.repository;

import org.jdbi.v3.core.Handle;
import io.github.gerarc.arqueo.domain.data.model.ChangeOperation;
import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;

/** SQL of the {@code change_log} table. The editable fields are stored as a properties text. */
public final class ChangeLogRepository {

    private final Handle handle;

    public ChangeLogRepository(Handle handle) {
        this.handle = handle;
    }

    public void insert(ChangeRecord change) {
        String now = change.at().toString();
        handle.execute("INSERT INTO change_log (id, at, actor, entity, entity_id, operation, before_values, after_values,"
                        + " created_at, updated_at, version) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)", change.id(), now, change.actor(), change.entity(), change.entityId(), change.operation().name(), write(change.before()), write(change.after()), now, now);
    }

    public void markUndone(UUID id, Instant at) {
        String now = at.toString();
        handle.execute("UPDATE change_log SET undone_at = ?, updated_at = ?, version = version + 1 WHERE id = ?", now, now, id);
    }

    public List<ChangeRecord> findByActor(String actor) {
        return handle.select("SELECT id, at, actor, entity, entity_id, operation, before_values, after_values, undone_at"
                        + " FROM change_log WHERE actor = ? AND deleted_at IS NULL ORDER BY at DESC, id", actor).map((rs, ctx) -> new ChangeRecord(UUID.fromString(rs.getString(1)), Instant.parse(rs.getString(2)),
                        rs.getString(3), rs.getString(4), rs.getString(5), ChangeOperation.valueOf(rs.getString(6)),
                        read(rs.getString(7)), read(rs.getString(8)), rs.getString(9) != null)).list();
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
