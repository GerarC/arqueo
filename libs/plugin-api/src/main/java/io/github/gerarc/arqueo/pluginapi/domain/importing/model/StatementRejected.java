package io.github.gerarc.arqueo.pluginapi.domain.importing.model;

import io.github.gerarc.arqueo.pluginapi.domain.event.model.ArqueoEvent;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresPermission;

/**
 * One file was not imported.
 *
 * @param code why, as a code such as {@code import.notReconciled} (never text of the file)
 */
@RequiresPermission(PluginPermission.READ_IMPORTS)
public record StatementRejected(String code) implements ArqueoEvent {
}
