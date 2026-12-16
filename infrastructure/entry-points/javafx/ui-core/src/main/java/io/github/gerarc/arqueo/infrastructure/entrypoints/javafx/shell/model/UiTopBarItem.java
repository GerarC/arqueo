package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model;

import javafx.scene.Node;

/**
 * A control a UI plugin puts in the top bar, between the health pill and the window controls.
 *
 * @param order where it comes: lower first (the tools menu of the window itself is at 50)
 * @param node  the control
 */
public record UiTopBarItem(int order, Node node) {
}
