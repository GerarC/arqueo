package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model;

import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import javafx.scene.Node;

import java.util.function.Supplier;

/**
 * One view a UI plugin offers to the window; the window lists the views by {@code order} in its menu and rail.
 *
 * @param id    the view it fills (for example {@code audit}); unique among the views of a window
 * @param title the text of its menu entry, already translated
 * @param icon  the icon of its entry in the rail
 * @param order where it comes in the menu: lower first
 * @param root  builds, or returns, the node shown in the centre area
 */
public record UiViewSlot(String id, String title, Icon icon, int order, Supplier<Node> root) {
}
