package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model;

import javafx.scene.Node;

import java.util.function.Supplier;

/**
 * A card a UI plugin adds to the general tab of the Settings window.
 *
 * @param order   where it comes: lower first
 * @param title   the title of the card, already translated
 * @param content builds the card content when Settings opens
 */
public record UiSettingsSection(int order, String title, Supplier<Node> content) {
}
