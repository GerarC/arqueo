package io.github.gerarc.arqueo.application.data.usecase;

import io.github.gerarc.arqueo.domain.data.api.ListPluginRecordsServicePort;
import io.github.gerarc.arqueo.domain.data.model.PluginRecord;
import io.github.gerarc.arqueo.domain.data.spi.PluginRecordQueryPort;

import java.util.List;
import java.util.Objects;

/** The records of one collection of one plugin. */
public final class ListPluginRecordsUseCase implements ListPluginRecordsServicePort {

    private final PluginRecordQueryPort queries;

    public ListPluginRecordsUseCase(PluginRecordQueryPort queries) {
        this.queries = Objects.requireNonNull(queries, "queries");
    }

    @Override
    public List<PluginRecord> listPluginRecords(String pluginId, String collection) {
        return queries.list(pluginId, collection);
    }
}
