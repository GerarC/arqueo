package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model;

/** What an entry of the views menu stands for: one of the application's views, or a view a plugin contributed. */
public sealed interface ViewTarget permits BuiltInTarget, PluginTarget {
}
