package io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.store.controller;

import io.github.gerarc.arqueo.domain.data.api.DeletePluginRecordServicePort;
import io.github.gerarc.arqueo.domain.data.api.ListPluginRecordsServicePort;
import io.github.gerarc.arqueo.domain.data.api.PutPluginRecordServicePort;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.PluginRecord;
import io.github.gerarc.arqueo.pluginapi.domain.data.exception.DataQueryFailedException;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException;
import io.github.gerarc.arqueo.pluginapi.domain.store.api.PluginStoreServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.store.model.StoredRecord;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.SCOPE_STORE;

/** The data one plugin keeps for itself. Built for one plugin: its id is part of every key, so it never sees another's. */
public final class PluginStoreController implements PluginStoreServicePort {

    private final PutPluginRecordServicePort put;
    private final ListPluginRecordsServicePort list;
    private final DeletePluginRecordServicePort delete;
    private final String pluginId;
    private final Set<String> scopes;

    public PluginStoreController(PutPluginRecordServicePort put, ListPluginRecordsServicePort list,
            DeletePluginRecordServicePort delete, String pluginId, Set<String> scopes) {
        this.put = put;
        this.list = list;
        this.delete = delete;
        this.pluginId = pluginId;
        this.scopes = Set.copyOf(scopes);
    }

    @Override
    public void put(String collection, String id, Map<String, String> values) {
        allowed();
        try {
            put.putPluginRecord(new PluginRecord(pluginId, collection, id, values));
        } catch (DataQueryException e) {
            throw new DataQueryFailedException(e.code(), e.getMessage());
        }
    }

    @Override
    public Optional<Map<String, String>> get(String collection, String id) {
        return list(collection).stream().filter(record -> record.id().equals(id)).findFirst()
                .map(StoredRecord::values);
    }

    @Override
    public List<StoredRecord> list(String collection) {
        allowed();
        return list.listPluginRecords(pluginId, collection).stream()
                .map(record -> new StoredRecord(record.id(), record.values())).toList();
    }

    @Override
    public void delete(String collection, String id) {
        allowed();
        delete.deletePluginRecord(pluginId, collection, id);
    }

    private void allowed() {
        if (!scopes.contains(SCOPE_STORE)) {
            throw new PluginPermissionException("The plugin has no scope " + SCOPE_STORE);
        }
    }
}
