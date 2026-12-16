package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model;

import javafx.beans.value.ObservableValue;
import javafx.scene.Node;

/**
 * A panel at the edge of the window.
 *
 * @param content the panel
 * @param badge   the number shown on its button while it is folded (zero hides the number)
 */
public record UiSidePanel(Node content, ObservableValue<Number> badge) {
}
