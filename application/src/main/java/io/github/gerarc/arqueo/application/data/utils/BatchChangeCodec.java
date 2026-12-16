package io.github.gerarc.arqueo.application.data.utils;

import io.github.gerarc.arqueo.domain.data.model.ChangeOperation;
import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.BATCH_FIELD_SEPARATOR;
import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.BATCH_META_SEPARATOR;
import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.ENTITY_BATCH;

/**
 * Packs the changes of a batch into the two maps of one change log entry and unpacks them again. Change number {@code n}
 * (four digits, in the order applied) keeps its entity, id and operation in {@code n#entity}, {@code n#id} and
 * {@code n#op} of the after map, and its fields in {@code n/field} of the before and after maps.
 */
public final class BatchChangeCodec {

    private static final String ENTITY = "entity";
    private static final String ID = "id";
    private static final String OP = "op";

    private BatchChangeCodec() {
    }

    /** The one log entry for these changes, in the order they were applied. */
    public static ChangeRecord encode(UUID id, Instant at, String actor, List<ChangeRecord> changes) {
        Map<String, String> before = new HashMap<>();
        Map<String, String> after = new HashMap<>();
        for (int i = 0; i < changes.size(); i++) {
            ChangeRecord change = changes.get(i);
            String n = "%04d".formatted(i);
            after.put(n + BATCH_META_SEPARATOR + ENTITY, change.entity());
            after.put(n + BATCH_META_SEPARATOR + ID, change.entityId());
            after.put(n + BATCH_META_SEPARATOR + OP, change.operation().name());
            change.before().forEach((field, value) -> before.put(n + BATCH_FIELD_SEPARATOR + field, value));
            change.after().forEach((field, value) -> after.put(n + BATCH_FIELD_SEPARATOR + field, value));
        }
        return new ChangeRecord(id, at, actor, ENTITY_BATCH, id.toString(), ChangeOperation.BATCH, before, after,
                false);
    }

    /** The changes of a batch entry, in the order they were applied. */
    public static List<ChangeRecord> decode(ChangeRecord batch) {
        Map<String, Map<String, String>> befores = new TreeMap<>();
        Map<String, Map<String, String>> afters = new TreeMap<>();
        Map<String, Map<String, String>> metas = new TreeMap<>();
        split(batch.before(), befores, null);
        split(batch.after(), afters, metas);
        List<ChangeRecord> changes = new ArrayList<>();
        for (Map.Entry<String, Map<String, String>> meta : metas.entrySet()) {
            changes.add(new ChangeRecord(batch.id(), batch.at(), batch.actor(), meta.getValue().get(ENTITY),
                    meta.getValue().get(ID), ChangeOperation.valueOf(meta.getValue().get(OP)),
                    befores.getOrDefault(meta.getKey(), Map.of()), afters.getOrDefault(meta.getKey(), Map.of()),
                    false));
        }
        return changes;
    }

    private static void split(Map<String, String> source, Map<String, Map<String, String>> fields,
            Map<String, Map<String, String>> metas) {
        source.forEach((key, value) -> {
            int meta = key.indexOf(BATCH_META_SEPARATOR);
            if (meta > 0) {
                metas.computeIfAbsent(key.substring(0, meta), n -> new HashMap<>())
                        .put(key.substring(meta + 1), value);
                return;
            }
            int field = key.indexOf(BATCH_FIELD_SEPARATOR);
            fields.computeIfAbsent(key.substring(0, field), n -> new HashMap<>()).put(key.substring(field + 1), value);
        });
    }
}
