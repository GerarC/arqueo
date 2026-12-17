package io.github.gerarc.arqueo.uikit.component.organism;

import io.github.gerarc.arqueo.uikit.component.organism.utils.DialogIcons;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.uikit.util.text.KitText;
import io.github.gerarc.arqueo.uikit.util.text.KitTexts;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

/** Tells the user something (information, a warning or an error) and waits for OK. */
public final class MessageDialog {

    private MessageDialog() {
    }

    /** @param title the window title, or null for none; the texts are already translated */
    public static void show(Window owner, Alert.AlertType type, String title, String text) {
        ButtonType ok = new ButtonType(KitTexts.get(KitText.OK), ButtonBar.ButtonData.OK_DONE);
        Alert alert = new Alert(type, text, ok);
        alert.initOwner(owner);
        if (title != null) {
            alert.setTitle(title);
        }
        alert.setHeaderText(null);
        DialogFrame.undecorate(alert, DialogIcons.of(toneOf(type)));
        alert.showAndWait();
    }

    private static Tone toneOf(Alert.AlertType type) {
        return switch (type) {
            case ERROR -> Tone.DANGER;
            case WARNING -> Tone.WARNING;
            case CONFIRMATION, INFORMATION, NONE -> Tone.INFO;
        };
    }
}
