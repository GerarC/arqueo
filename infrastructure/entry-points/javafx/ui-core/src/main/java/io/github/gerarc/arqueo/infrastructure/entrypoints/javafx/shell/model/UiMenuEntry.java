package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model;

/**
 * An entry of the tools menu of the top bar, which also becomes a command of the palette.
 *
 * @param order  where it comes in the menu: lower first
 * @param title  the text, already translated
 * @param action what it does
 */
public record UiMenuEntry(int order, String title, Runnable action) {
}
