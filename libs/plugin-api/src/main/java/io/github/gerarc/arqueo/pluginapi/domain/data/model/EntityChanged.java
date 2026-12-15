package io.github.gerarc.arqueo.pluginapi.domain.data.model;

import io.github.gerarc.arqueo.pluginapi.domain.event.model.ArqueoEvent;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresPermission;

/**
 * A row of an editable entity was changed through the data layer, by Arqueo or by a plugin. Only identifiers: the
 * values are read with the data port. A plugin is never told about the changes it made itself. Subscribing needs
 * {@link PluginPermission#READ_CHANGES}.
 *
 * @param entity    the entity changed
 * @param entityId  the row changed
 * @param operation {@code CREATE} or {@code UPDATE}
 * @param actor     {@code app}, or the id of the plugin that made the change
 */
@RequiresPermission(PluginPermission.READ_CHANGES)
public record EntityChanged(String entity, String entityId, String operation, String actor) implements ArqueoEvent {
}
