package io.github.gerarc.arqueo.pluginapi.domain.movement.api;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.RequiresPermission;
import io.github.gerarc.arqueo.pluginapi.domain.movement.model.MovementPage;
import io.github.gerarc.arqueo.pluginapi.domain.movement.model.MovementRequest;

/** Read-only access to the user's transactions. Needs the permission {@code READ_MOVEMENTS}. */
@RequiresPermission(PluginPermission.READ_MOVEMENTS)
public interface ReadMovementsServicePort {

    /** The movements of the request; calls may take a moment, so do not make them on a UI thread. */
    MovementPage movements(MovementRequest request);
}
