package io.github.gerarc.arqueo.pluginapi.domain.data.model;

import io.github.gerarc.arqueo.pluginapi.domain.event.model.ArqueoEvent;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresPermission;

/**
 * The classification rules ran and changed something.
 *
 * @param matched movements a rule classifies
 * @param written classifications created or changed
 * @param cleared classifications removed because no rule matches any more
 */
@RequiresPermission(PluginPermission.READ_CHANGES)
public record ClassificationRulesApplied(int matched, int written, int cleared) implements ArqueoEvent {
}
