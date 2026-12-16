package io.github.gerarc.arqueo.kernel.service;

/** A registered service and the plugin that provides it. */
public record Provided(String pluginId, Object service) {
}
