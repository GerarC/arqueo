package io.github.gerarc.arqueo.domain.data.api;

/** Removes a record from the data of one plugin. */
public interface DeletePluginRecordServicePort {

    void deletePluginRecord(String pluginId, String collection, String id);
}
