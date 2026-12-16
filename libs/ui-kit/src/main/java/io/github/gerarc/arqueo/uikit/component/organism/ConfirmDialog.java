package io.github.gerarc.arqueo.uikit.component.organism;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

/** Asks the user to confirm an action with OK and Cancel. */
public final class ConfirmDialog {

    private ConfirmDialog() {
    }

    /** @return true when the user chose OK; the text is already translated */
    public static boolean ask(Window owner, String text) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, text, ButtonType.OK, ButtonType.CANCEL);
        confirm.initOwner(owner);
        confirm.setHeaderText(null);
        DialogFrame.undecorate(confirm);
        return confirm.showAndWait().filter(button -> button == ButtonType.OK).isPresent();
    }
}
