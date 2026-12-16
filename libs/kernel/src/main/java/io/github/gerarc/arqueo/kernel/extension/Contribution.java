package io.github.gerarc.arqueo.kernel.extension;

/** One contribution to an extension point and the plugin that made it. */
public record Contribution(String pluginId, Object value) {
}
