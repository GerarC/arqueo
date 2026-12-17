package io.github.gerarc.arqueo.uikit.component.molecule.utils;

import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.StackPane;

/** The parts of one item of a navigation menu. */
public record NavEntry(ToggleButton button, Label text, Label badge, StackPane iconSlot) {
}
