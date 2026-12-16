package io.github.gerarc.arqueo.application.shared.kernel.extension;

/** One contribution to an extension point and the plugin that made it. */
public record Contribution(String pluginId, Object value) {
}
