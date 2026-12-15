package io.github.gerarc.arqueo.domain.data.spi;

import io.github.gerarc.arqueo.domain.data.model.PluginRecord;

import java.util.List;

/** Reads the data plugins keep for themselves. */
public interface PluginRecordQueryPort {

    List<PluginRecord> list(String pluginId, String collection);

    /** How many records the plugin keeps in all its collections. */
    int count(String pluginId);

    boolean exists(String pluginId, String collection, String id);
}
