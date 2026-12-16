package io.github.gerarc.arqueo.domain.data.model;

import java.util.Map;
import java.util.Objects;

/**
 * One record of the data a plugin keeps for itself. It lives in a collection of that plugin and is invisible to every
 * other plugin and to the application's own entities.
 */
public record PluginRecord(String pluginId, String collection, String id, Map<String, String> values) {

    public PluginRecord {
        Objects.requireNonNull(pluginId, "pluginId");
        Objects.requireNonNull(collection, "collection");
        Objects.requireNonNull(id, "id");
        values = Map.copyOf(values);
    }
}
