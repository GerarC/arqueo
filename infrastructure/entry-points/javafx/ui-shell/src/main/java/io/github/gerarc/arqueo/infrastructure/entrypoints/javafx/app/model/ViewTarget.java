package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model;

/** What an entry of the views menu stands for: a view a UI plugin offers, or a view a user plugin contributed. */
public sealed interface ViewTarget permits ModuleTarget, PluginTarget {
}
