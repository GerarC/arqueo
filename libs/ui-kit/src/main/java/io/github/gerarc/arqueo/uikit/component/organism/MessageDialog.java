package io.github.gerarc.arqueo.uikit.component.organism;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

/** Tells the user something (information, a warning or an error) and waits for OK. */
public final class MessageDialog {

    private MessageDialog() {
    }

    /** @param title the window title, or null for none; the texts are already translated */
    public static void show(Window owner, Alert.AlertType type, String title, String text) {
        Alert alert = new Alert(type, text, ButtonType.OK);
        alert.initOwner(owner);
        if (title != null) {
            alert.setTitle(title);
        }
        alert.setHeaderText(null);
        DialogFrame.undecorate(alert);
        alert.showAndWait();
    }
}
