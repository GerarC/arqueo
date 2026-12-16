package io.github.gerarc.arqueo.domain.data.api;

import io.github.gerarc.arqueo.domain.data.model.PluginRecord;

import java.util.List;

/** The records of one collection of one plugin. */
public interface ListPluginRecordsServicePort {

    List<PluginRecord> listPluginRecords(String pluginId, String collection);
}
