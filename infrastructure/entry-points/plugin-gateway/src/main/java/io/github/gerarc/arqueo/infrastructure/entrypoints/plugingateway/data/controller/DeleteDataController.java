package io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.controller;

import io.github.gerarc.arqueo.domain.data.api.DeleteEntityServicePort;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.DeleteEntityCommand;
import io.github.gerarc.arqueo.pluginapi.domain.data.api.DeleteDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.data.exception.DataQueryFailedException;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DeleteRequest;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException;

import java.util.Set;

/** What one plugin may delete: it needs the scope {@code data:<entity>:write}; the actor of the log is the plugin. */
public final class DeleteDataController implements DeleteDataServicePort {

    private final DeleteEntityServicePort delete;
    private final String pluginId;
    private final Set<String> scopes;

    public DeleteDataController(DeleteEntityServicePort delete, String pluginId, Set<String> scopes) {
        this.delete = delete;
        this.pluginId = pluginId;
        this.scopes = Set.copyOf(scopes);
    }

    @Override
    public void delete(DeleteRequest request) {
        if (!scopes.contains("data:" + request.entity() + ":write")) {
            throw new PluginPermissionException("The plugin has no scope data:" + request.entity() + ":write");
        }
        try {
            delete.deleteEntity(new DeleteEntityCommand(request.entity(), request.id(), pluginId));
        } catch (DataQueryException e) {
            throw new DataQueryFailedException(e.code(), e.getMessage());
        }
    }
}
