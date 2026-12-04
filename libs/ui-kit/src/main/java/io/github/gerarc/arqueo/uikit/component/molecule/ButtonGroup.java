package io.github.gerarc.arqueo.uikit.component.molecule;

import javafx.scene.control.ButtonBase;
import javafx.scene.layout.HBox;

import java.util.List;

/**
 * Buttons joined into one control (previous / next, a toggle row): no gap, shared borders and rounded corners only at
 * the two ends. The buttons keep their own behaviour; this class only arranges and styles them.
 */
public final class ButtonGroup extends HBox {

    public ButtonGroup(ButtonBase... buttons) {
        getStyleClass().add("uk-button-group");
        List<ButtonBase> list = List.of(buttons);
        for (int i = 0; i < list.size(); i++) {
            ButtonBase button = list.get(i);
            button.getStyleClass().add(position(i, list.size()));
            getChildren().add(button);
        }
    }

    private static String position(int index, int count) {
        if (count == 1) {
            return "uk-group-only";
        }
        if (index == 0) {
            return "uk-group-first";
        }
        return index == count - 1 ? "uk-group-last" : "uk-group-middle";
    }
}
