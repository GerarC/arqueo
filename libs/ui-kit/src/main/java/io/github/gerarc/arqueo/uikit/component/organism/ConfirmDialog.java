package io.github.gerarc.arqueo.uikit.component.organism;

import io.github.gerarc.arqueo.uikit.component.organism.utils.DialogIcons;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.uikit.util.text.KitText;
import io.github.gerarc.arqueo.uikit.util.text.KitTexts;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.stage.Window;

/** Asks the user to confirm an action; the buttons are in the language of the application. */
public final class ConfirmDialog {

    private ConfirmDialog() {
    }

    /** @return true when the user chose OK; the text is already translated */
    public static boolean ask(Window owner, String text) {
        return ask(owner, text, null, false);
    }

    /**
     * Asks with a named action button ("Delete") instead of OK. A destructive action gets the danger style and a
     * warning icon, and Cancel is the default button, so pressing Enter by habit does not destroy anything.
     *
     * @param confirmLabel the text of the action button, or null for OK
     */
    public static boolean ask(Window owner, String text, String confirmLabel, boolean destructive) {
        ButtonType confirm = new ButtonType(confirmLabel == null ? KitTexts.get(KitText.OK) : confirmLabel,
                destructive ? ButtonBar.ButtonData.OTHER : ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType(KitTexts.get(KitText.CANCEL), ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, text, confirm, cancel);
        alert.initOwner(owner);
        alert.setHeaderText(null);
        DialogFrame.undecorate(alert, DialogIcons.of(destructive ? Tone.WARNING : Tone.INFO));
        if (destructive) {
            DialogPane pane = alert.getDialogPane();
            Button action = (Button) pane.lookupButton(confirm);
            action.setDefaultButton(false);
            action.getStyleClass().add("danger");
            ((Button) pane.lookupButton(cancel)).setDefaultButton(true);
        }
        return alert.showAndWait().filter(button -> button == confirm).isPresent();
    }
}
