package io.github.gerarc.arqueo.application.shared.kernel.service;

/** A registered service and the plugin that provides it. */
public record Provided(String pluginId, Object service) {
}
