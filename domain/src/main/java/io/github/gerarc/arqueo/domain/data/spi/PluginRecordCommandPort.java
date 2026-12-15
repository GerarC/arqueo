package io.github.gerarc.arqueo.domain.data.spi;

import io.github.gerarc.arqueo.domain.data.model.PluginRecord;

import java.time.Instant;

/** Writes the data plugins keep for themselves. */
public interface PluginRecordCommandPort {

    /** Creates the record or replaces its values. */
    void put(PluginRecord record, Instant at);

    void delete(String pluginId, String collection, String id, Instant at);
}
