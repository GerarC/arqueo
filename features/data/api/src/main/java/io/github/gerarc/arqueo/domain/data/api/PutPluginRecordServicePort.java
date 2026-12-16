package io.github.gerarc.arqueo.domain.data.api;

import io.github.gerarc.arqueo.domain.data.model.PluginRecord;

/** Stores a record in the data of one plugin. */
public interface PutPluginRecordServicePort {

    /** @throws io.github.gerarc.arqueo.domain.data.exception.DataQueryException when a name or value is not valid or the plugin is over its limit */
    void putPluginRecord(PluginRecord record);
}
