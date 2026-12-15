package io.github.gerarc.arqueo.pluginapi.domain.importing.model;

import io.github.gerarc.arqueo.pluginapi.domain.importing.spi.ImportListener;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresPermission;

import java.util.Objects;

import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.KIND_IMPORT_LISTENER;

/**
 * Listens to the imports of statements. It needs the {@link PluginPermission#READ_IMPORTS} permission: a plugin that
 * contributes it without declaring the permission fails to load.
 *
 * @param id       unique among the import listeners, prefix it with your plugin's name
 * @param listener what is told when an import ends
 */
@RequiresPermission(PluginPermission.READ_IMPORTS)
public record ImportListenerContribution(String id, ImportListener listener) implements Contribution {

    public ImportListenerContribution {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(listener, "listener");
    }

    @Override
    public String kind() {
        return KIND_IMPORT_LISTENER;
    }
}
