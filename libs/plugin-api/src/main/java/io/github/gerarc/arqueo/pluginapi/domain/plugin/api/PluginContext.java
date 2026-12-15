package io.github.gerarc.arqueo.pluginapi.domain.plugin.api;

import io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.PluginPermission;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;
import java.util.Set;

/** What the application gives a plugin when it registers: a way to contribute and to reach the granted ports. */
public interface PluginContext {

    /** Adds something to the application. Only valid while {@link ArqueoPlugin#register} runs. */
    void contribute(Contribution contribution);

    /** The permissions the plugin declared and the user approved. */
    Set<PluginPermission> granted();

    /**
     * Where the plugin runs its own background work: one thread, owned by Arqueo and closed when the plugin stops.
     * Threads a plugin starts itself are never stopped, so do not.
     */
    java.util.concurrent.Executor executor();

    /** The data scopes the plugin declared and the user approved, such as {@code data:movement:read}. */
    Set<String> grantedScopes();

    /**
     * A read-only port of the application.
     *
     * @throws PluginPermissionException when the port is not offered or its permission was not declared
     */
    <T> T port(Class<T> type);

    /** The plugin's own settings, kept between runs. It needs no permission: no other plugin can read it. */
    PluginSettings settings();
}
