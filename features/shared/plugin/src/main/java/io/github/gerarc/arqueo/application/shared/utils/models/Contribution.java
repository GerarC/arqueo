package io.github.gerarc.arqueo.application.shared.utils.models;

/** One contribution to an extension point and the plugin that made it. */
public record Contribution(String pluginId, Object value) {
}
