package io.github.gerarc.arqueo.uikit.component.organism;

import io.github.gerarc.arqueo.uikit.component.organism.model.TextPromptDialogTexts;
import java.util.Optional;
import java.util.function.Supplier;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/** A dialog that asks for one line of text, with an initial value and a maximum length. */
public final class TextPromptDialog {

    private TextPromptDialog() {
    }

    /** Shows the dialog and waits; must be called on the FX thread. Empty when cancelled. */
    public static Optional<String> show(Window owner, TextPromptDialogTexts texts, String initialValue, int maxLength) {
        Dialog<String> dialog = new Dialog<>();
        dialog.initOwner(owner);
        dialog.setTitle(texts.title());
        dialog.setHeaderText(texts.header());
        ButtonType ok = new ButtonType(texts.ok(), ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType(texts.cancel(), ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(ok, cancel);

        TextField field = new TextField(initialValue == null ? "" : initialValue);
        field.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().length() <= maxLength ? change : null));
        VBox content = new VBox(8, new Label(texts.label()), field);
        content.setPadding(new Insets(8, 0, 0, 0));
        dialog.getDialogPane().setContent(content);
        dialog.setOnShown(_ -> {
            field.requestFocus();
            field.selectAll();
        });
        dialog.setResultConverter(button -> button == ok ? field.getText() : null);
        DialogFrame.undecorate(dialog);
        return dialog.showAndWait();
    }

    /** Asks from any thread: on a worker thread it blocks until the user answers on the FX thread. */
    public static Optional<String> promptFromWorker(Supplier<Window> owner, TextPromptDialogTexts texts, String initialValue,
            int maxLength) {
        return FxCall.onFxThread(() -> show(owner == null ? null : owner.get(), texts, initialValue, maxLength));
    }
}
