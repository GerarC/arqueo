package io.github.gerarc.arqueo.application.shared.kernel.extension;

import io.github.gerarc.arqueo.domain.shared.spi.ContributionListener;

/** A listener of an extension point and the plugin that owns it. */
public record ListenerEntry(String pluginId, ContributionListener<Object> listener) {
}
