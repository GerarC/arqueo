package io.github.gerarc.arqueo.pluginapi.domain.data.api;

import io.github.gerarc.arqueo.pluginapi.domain.data.exception.DataQueryFailedException;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.SaveRequest;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresScope;

/**
 * Changes the editable fields of one row, through the same rules the application's own screens use. Needs the scope
 * {@code data:<entity>:write} of the entity. Every change is logged with the id of the plugin and the user can undo all
 * the changes of a plugin in Settings. Facts read from documents can never be written.
 */
@RequiresScope("data:")
public interface SaveDataServicePort {

    /**
     * @return the id of the row
     * @throws PluginPermissionException when the plugin has no write scope for the entity
     * @throws DataQueryFailedException  when the entity or a field is not editable, the row does not exist or a value is not valid
     */
    String save(SaveRequest request);
}
