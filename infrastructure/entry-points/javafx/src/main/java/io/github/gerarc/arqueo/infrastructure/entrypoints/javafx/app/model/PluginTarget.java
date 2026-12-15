package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.PluginViewHost;

/** A view a plugin contributed. */
public record PluginTarget(PluginViewHost view) implements ViewTarget {
}
