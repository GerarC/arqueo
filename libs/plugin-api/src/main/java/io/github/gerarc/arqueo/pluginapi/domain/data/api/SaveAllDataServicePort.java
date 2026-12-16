package io.github.gerarc.arqueo.pluginapi.domain.data.api;

import io.github.gerarc.arqueo.pluginapi.domain.data.exception.DataQueryFailedException;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.SaveAllRequest;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresScope;

import java.util.List;

/**
 * Applies several changes together: all of them or none, as one entry of the change log. Needs the scope
 * {@code data:<entity>:write} of every entity in the batch.
 */
@RequiresScope("data:")
public interface SaveAllDataServicePort {

    /**
     * @return the ids of the rows saved, in order
     * @throws PluginPermissionException when the plugin lacks a write scope of one of the entities
     * @throws DataQueryFailedException  when one change is not valid; then none of the batch is applied
     */
    List<String> saveAll(SaveAllRequest request);
}
