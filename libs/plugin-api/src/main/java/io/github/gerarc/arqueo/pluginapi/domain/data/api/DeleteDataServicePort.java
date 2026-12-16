package io.github.gerarc.arqueo.pluginapi.domain.data.api;

import io.github.gerarc.arqueo.pluginapi.domain.data.exception.DataQueryFailedException;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DeleteRequest;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresScope;

/**
 * Deletes one row of an entity whose rows can be deleted (today: {@code rule}). Needs the scope
 * {@code data:<entity>:write}. The deletion is logged, and the user can undo it in Settings.
 */
@RequiresScope("data:")
public interface DeleteDataServicePort {

    /**
     * @throws PluginPermissionException when the plugin has no write scope for the entity
     * @throws DataQueryFailedException  when the entity has no deletable rows or the row does not exist
     */
    void delete(DeleteRequest request);
}
