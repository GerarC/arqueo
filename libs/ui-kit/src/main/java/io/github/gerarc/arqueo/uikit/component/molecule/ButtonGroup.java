package io.github.gerarc.arqueo.uikit.component.molecule;

import javafx.scene.control.ButtonBase;
import javafx.scene.layout.HBox;

import java.util.List;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ButtonGroupConstants.FIRST_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ButtonGroupConstants.LAST_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ButtonGroupConstants.MIDDLE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ButtonGroupConstants.ONLY_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.ButtonGroupConstants.STYLE_CLASS;

/**
 * Buttons joined into one control (previous / next, a toggle row): no gap, shared borders and rounded corners only at
 * the two ends. The buttons keep their own behaviour; this class only arranges and styles them.
 */
public final class ButtonGroup extends HBox {

    public ButtonGroup(ButtonBase... buttons) {
        getStyleClass().add(STYLE_CLASS);
        List<ButtonBase> list = List.of(buttons);
        for (int i = 0; i < list.size(); i++) {
            ButtonBase button = list.get(i);
            button.getStyleClass().add(position(i, list.size()));
            getChildren().add(button);
        }
    }

    private static String position(int index, int count) {
        if (count == 1) {
            return ONLY_CLASS;
        }
        if (index == 0) {
            return FIRST_CLASS;
        }
        return index == count - 1 ? LAST_CLASS : MIDDLE_CLASS;
    }
}
