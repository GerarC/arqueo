package io.github.gerarc.arqueo.pluginapi.domain.data.api;

import io.github.gerarc.arqueo.pluginapi.domain.data.exception.DataQueryFailedException;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.EntityInfo;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresScope;

import java.util.List;

/**
 * Read access to the user's data as a catalog of entities (movement, category, ...), not as tables. Every call is
 * checked against the scopes the plugin declared: {@code data:<entity>:read} for an entity and
 * {@code data:<entity>.<field>:read} for a sensitive field of it. Ask for it with {@code context.port(...)} once the
 * plugin declared at least one {@code data:} scope; calls may take a moment, so do not make them on a UI thread.
 */
@RequiresScope("data:")
public interface QueryDataServicePort {

    /** The entities the plugin may read, with the fields of each that it may see. */
    List<EntityInfo> entities();

    /**
     * @throws PluginPermissionException  when the query needs an entity or field the plugin has no scope for
     * @throws DataQueryFailedException   when the query names an unknown entity or field, or a value of the wrong type
     */
    DataRows query(DataQuery query);
}
