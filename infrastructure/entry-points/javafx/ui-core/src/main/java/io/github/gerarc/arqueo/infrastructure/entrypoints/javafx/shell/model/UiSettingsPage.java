package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model;

import javafx.scene.Node;

import java.util.function.Supplier;

/**
 * A tab a UI plugin adds to the Settings window.
 *
 * @param order    where it comes: lower first
 * @param tabTitle the text of the tab, already translated
 * @param title    the title of the card in the tab
 * @param content  builds the content when Settings opens
 */
public record UiSettingsPage(int order, String tabTitle, String title, Supplier<Node> content) {
}
