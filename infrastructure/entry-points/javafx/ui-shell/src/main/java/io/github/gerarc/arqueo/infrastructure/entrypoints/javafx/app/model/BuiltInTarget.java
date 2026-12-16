package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.ViewMode;
/** One of the application's own views. */
public record BuiltInTarget(ViewMode mode) implements ViewTarget {
}
