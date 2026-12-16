package io.github.gerarc.arqueo.kernel.extension;

import io.github.gerarc.arqueo.kernelapi.extension.spi.ContributionListener;

/** A listener of an extension point and the plugin that owns it. */
public record ListenerEntry(String pluginId, ContributionListener<Object> listener) {
}
