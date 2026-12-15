package io.github.gerarc.arqueo.pluginapi.domain.store.api;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresScope;
import io.github.gerarc.arqueo.pluginapi.domain.store.model.StoredRecord;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The data a plugin keeps for itself, in collections of its own. Needs the scope {@code store:own}. Other plugins and
 * the application's entities never see it; Arqueo keeps it in its database, so it is backed up with the rest and
 * survives a new version of the plugin. Names (collection, record id, field) use letters, digits, dots, hyphens and
 * underscores up to 100 characters; a value is text up to 10 000 characters; one plugin keeps at most 10 000 records.
 */
@RequiresScope("store:")
public interface PluginStoreServicePort {

    /** Creates the record or replaces its fields. */
    void put(String collection, String id, Map<String, String> values);

    Optional<Map<String, String>> get(String collection, String id);

    /** Every record of the collection, by id. */
    List<StoredRecord> list(String collection);

    void delete(String collection, String id);
}
