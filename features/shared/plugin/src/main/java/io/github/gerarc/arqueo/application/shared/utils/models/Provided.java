package io.github.gerarc.arqueo.application.shared.utils.models;

/** A registered service and the plugin that provides it. */
public record Provided(String pluginId, Object service) {
}
