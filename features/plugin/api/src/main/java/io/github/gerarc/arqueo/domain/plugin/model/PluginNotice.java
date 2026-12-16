package io.github.gerarc.arqueo.domain.plugin.model;

/**
 * A short notice a plugin asked the application to show.
 *
 * @param pluginId the plugin that sent it
 * @param message  the text, in the language the plugin chose
 * @param level    {@code INFO}, {@code WARNING} or {@code ERROR}
 */
public record PluginNotice(String pluginId, String message, String level) {
}
