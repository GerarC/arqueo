package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;

/** One of the views the UI plugins offer to the window. */
public record ModuleTarget(UiViewSlot slot) implements ViewTarget {
}
