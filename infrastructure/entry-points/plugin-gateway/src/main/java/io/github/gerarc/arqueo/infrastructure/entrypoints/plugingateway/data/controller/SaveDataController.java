package io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.controller;

import io.github.gerarc.arqueo.domain.data.api.SaveEntityServicePort;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.SaveEntityCommand;
import io.github.gerarc.arqueo.pluginapi.domain.data.api.SaveDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.data.exception.DataQueryFailedException;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.SaveRequest;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException;

import java.util.Set;

/**
 * What one plugin may change. Built for one plugin: it needs the scope {@code data:<entity>:write} for the entity, and
 * every change is logged with the id of the plugin as the actor, so it can be listed and undone later.
 */
public final class SaveDataController implements SaveDataServicePort {

    private final SaveEntityServicePort save;
    private final String pluginId;
    private final Set<String> scopes;

    public SaveDataController(SaveEntityServicePort save, String pluginId, Set<String> scopes) {
        this.save = save;
        this.pluginId = pluginId;
        this.scopes = Set.copyOf(scopes);
    }

    @Override
    public String save(SaveRequest request) {
        if (!scopes.contains("data:" + request.entity() + ":write")) {
            throw new PluginPermissionException("The plugin has no scope data:" + request.entity() + ":write");
        }
        try {
            return save.saveEntity(new SaveEntityCommand(request.entity(), request.id(), request.values(), pluginId));
        } catch (DataQueryException e) {
            throw new DataQueryFailedException(e.code(), e.getMessage());
        }
    }
}
