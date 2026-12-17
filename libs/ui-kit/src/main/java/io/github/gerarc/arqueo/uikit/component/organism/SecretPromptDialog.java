package io.github.gerarc.arqueo.uikit.component.organism;

import io.github.gerarc.arqueo.uikit.component.organism.model.SecretPromptDialogTexts;
import io.github.gerarc.arqueo.uikit.util.text.KitText;
import io.github.gerarc.arqueo.uikit.util.text.KitTexts;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.util.Optional;
import java.util.function.Supplier;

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
        // An empty secret is never an answer: the button stays off until something is typed.
        DialogFrame.requireValid(dialog, ok, Bindings.createStringBinding(
                () -> field.getText().isEmpty() ? KitTexts.get(KitText.REQUIRED) : "", field.textProperty()));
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
