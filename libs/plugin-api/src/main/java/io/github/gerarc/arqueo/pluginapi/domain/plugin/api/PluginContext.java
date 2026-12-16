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

    /**
     * Offers a service to the plugins that depend on this one. Only while the plugin registers. The service runs on this
     * plugin's own thread with a time limit.
     *
     * @param name lowercase letters, digits, dots and hyphens
     */
    default void provide(String name, io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.PluginService service) {
        throw new UnsupportedOperationException("This plugin cannot offer services");
    }

    /**
     * Calls a service another plugin offers. The plugin must have declared that one in {@code requires} or
     * {@code optional}; the answer is plain data.
     *
     * @throws io.github.gerarc.arqueo.pluginapi.domain.plugin.exception.PluginPermissionException when the plugin did
     *         not declare that dependency, or it is not running or does not offer the service
     */
    default java.util.Map<String, Object> call(String pluginId, String service, java.util.Map<String, Object> request) {
        throw new UnsupportedOperationException("This plugin cannot call services");
    }

    /**
     * A text of the plugin in the language of the user, from {@code i18n/messages_<language>.properties} in the plugin
     * folder (then {@code messages.properties}); the key itself when there is none. {@code {0}}, {@code {1}}... are
     * replaced by the arguments.
     */
    default String text(String key, Object... arguments) {
        return key;
    }

    /**
     * Shows the user a short notice (a toast) that says which plugin sent it. At most 5 a minute, up to 200 characters;
     * more is dropped silently. Use {@link #text} for the user's language.
     */
    default void notify(String message, io.github.gerarc.arqueo.pluginapi.domain.plugin.model.NoticeLevel level) {
        throw new UnsupportedOperationException("This plugin cannot show notices");
    }
}
