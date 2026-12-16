package io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.controller;

import io.github.gerarc.arqueo.domain.data.api.SaveEntitiesServicePort;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.DeleteEntityCommand;
import io.github.gerarc.arqueo.domain.data.model.SaveEntitiesCommand;
import io.github.gerarc.arqueo.domain.data.model.SaveEntityCommand;
import io.github.gerarc.arqueo.pluginapi.domain.data.api.SaveAllDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.data.exception.DataQueryFailedException;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DeleteRequest;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.SaveAllRequest;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.SaveRequest;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException;

import java.util.List;
import java.util.Set;

/** What one plugin may change in one batch: every entity of the batch needs its {@code data:<entity>:write} scope. */
public final class SaveAllDataController implements SaveAllDataServicePort {

    private final SaveEntitiesServicePort saveEntities;
    private final String pluginId;
    private final Set<String> scopes;

    public SaveAllDataController(SaveEntitiesServicePort saveEntities, String pluginId, Set<String> scopes) {
        this.saveEntities = saveEntities;
        this.pluginId = pluginId;
        this.scopes = Set.copyOf(scopes);
    }

    @Override
    public List<String> saveAll(SaveAllRequest request) {
        request.saves().stream().map(SaveRequest::entity).forEach(this::require);
        request.deletes().stream().map(DeleteRequest::entity).forEach(this::require);
        try {
            return saveEntities.saveEntities(new SaveEntitiesCommand(pluginId,
                    request.saves().stream()
                            .map(save -> new SaveEntityCommand(save.entity(), save.id(), save.values(), pluginId))
                            .toList(),
                    request.deletes().stream()
                            .map(delete -> new DeleteEntityCommand(delete.entity(), delete.id(), pluginId)).toList()));
        } catch (DataQueryException e) {
            throw new DataQueryFailedException(e.code(), e.getMessage());
        }
    }

    private void require(String entity) {
        if (!scopes.contains("data:" + entity + ":write")) {
            throw new PluginPermissionException("The plugin has no scope data:" + entity + ":write");
        }
    }
}
