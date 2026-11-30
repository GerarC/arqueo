package io.github.gerarc.arqueo.uikit.component.organism;

import io.github.gerarc.arqueo.uikit.component.organism.model.SecretPromptDialogTexts;
import java.util.Optional;
import java.util.function.Supplier;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/**
 * A dialog that asks for a secret (a password). The field is cleared once its content was read, and nothing is
 * logged. All texts are supplied (translated) by the caller.
 */
public final class SecretPromptDialog {

    private SecretPromptDialog() {
    }

    /** Shows the dialog and waits; must be called on the FX thread. Empty when cancelled. */
    public static Optional<char[]> show(Window owner, SecretPromptDialogTexts texts) {
        Dialog<char[]> dialog = new Dialog<>();
        dialog.initOwner(owner);
        dialog.setTitle(texts.title());
        dialog.setHeaderText(texts.header());
        ButtonType ok = new ButtonType(texts.ok(), ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType(texts.cancel(), ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(ok, cancel);

        PasswordField field = new PasswordField();
        VBox content = new VBox(8, new Label(texts.label()), field);
        content.setPadding(new Insets(8, 0, 0, 0));
        dialog.getDialogPane().setContent(content);
        dialog.setOnShown(_ -> field.requestFocus());
        dialog.setResultConverter(button -> {
            if (button != ok) {
                field.clear();
                return null;
            }
            char[] secret = field.getText().toCharArray();
            field.clear();
            return secret;
        });
        DialogFrame.undecorate(dialog);
        return dialog.showAndWait();
    }

    /**
     * Asks from any thread: on a worker thread it hands the dialog to the FX thread and blocks until the
     * user answers.
     */
    public static Optional<char[]> promptFromWorker(Supplier<Window> owner, SecretPromptDialogTexts texts) {
        return FxCall.onFxThread(() -> show(owner == null ? null : owner.get(), texts));
    }
}
