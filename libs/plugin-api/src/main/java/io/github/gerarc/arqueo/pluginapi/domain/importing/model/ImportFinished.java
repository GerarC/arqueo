package io.github.gerarc.arqueo.pluginapi.domain.importing.model;

import io.github.gerarc.arqueo.pluginapi.domain.event.model.ArqueoEvent;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresPermission;

/**
 * An import of statements ended, after its data was stored. Only counts: no file name, path or content of a statement
 * reaches a plugin through this event. Subscribing needs {@link PluginPermission#READ_IMPORTS}.
 *
 * @param imported        files read and stored
 * @param alreadyImported files that were stored before (the same bytes)
 * @param failed          files that could not be read, parsed or reconciled
 * @param unsupported     files no parser recognized
 */
@RequiresPermission(PluginPermission.READ_IMPORTS)
public record ImportFinished(int imported, int alreadyImported, int failed, int unsupported) implements ArqueoEvent {

    public ImportFinished {
        if (imported < 0 || alreadyImported < 0 || failed < 0 || unsupported < 0) {
            throw new IllegalArgumentException("Counts cannot be negative");
        }
    }
}
