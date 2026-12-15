package io.github.gerarc.arqueo.pluginapi.domain.store.model;

import java.util.Map;

/**
 * One record of the data a plugin keeps for itself.
 *
 * @param id     the record's name inside its collection
 * @param values field name to text
 */
public record StoredRecord(String id, Map<String, String> values) {

    public StoredRecord {
        values = Map.copyOf(values);
    }
}
