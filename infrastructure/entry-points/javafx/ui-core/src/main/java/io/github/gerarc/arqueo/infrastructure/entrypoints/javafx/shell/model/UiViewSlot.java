package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model;

import javafx.scene.Node;

import java.util.function.Supplier;

/**
 * One view a UI plugin offers to the window.
 *
 * @param id   the view it fills: the lower-case name of the menu entry it is shown under (for example {@code audit})
 * @param root builds, or returns, the node shown in the centre area
 */
public record UiViewSlot(String id, Supplier<Node> root) {
}
