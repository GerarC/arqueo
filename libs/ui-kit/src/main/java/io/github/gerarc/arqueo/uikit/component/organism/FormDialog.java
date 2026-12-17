package io.github.gerarc.arqueo.uikit.component.organism;

import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.molecule.FormGrid;
import io.github.gerarc.arqueo.uikit.component.organism.model.FormSubmitter;
import io.github.gerarc.arqueo.uikit.theme.Theme;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.uikit.util.text.KitText;
import io.github.gerarc.arqueo.uikit.util.text.KitTexts;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * A dialog with a form: an optional explanation, a grid of labelled fields, nodes of its own, and Save and Cancel. It is
 * framed like the other dialogs (own title bar, Esc cancels, Enter saves) and:
 * <ul>
 *   <li>Save stays disabled while the problem text is not empty, and the reason is written in the dialog;
 *   <li>Save runs the {@link FormSubmitter}: the dialog closes when it accepts and shows its message, staying open, when
 *       it rejects, so a refused draft is never lost;
 *   <li>an extra action (Clear, Reset) closes the dialog and runs after it.
 * </ul>
 * Build it, add the fields, then call {@link #showAndWait()}; it answers whether the form was saved.
 */
public final class FormDialog {

    private final Dialog<ButtonType> dialog = new Dialog<>();
    private final FormGrid grid = new FormGrid();
    private final VBox content = new VBox(S);
    private final VBox errorSlot = new VBox();
    private final ButtonType save = new ButtonType(KitTexts.get(KitText.SAVE), ButtonBar.ButtonData.OK_DONE);
    private final ButtonType cancel = new ButtonType(KitTexts.get(KitText.CANCEL), ButtonBar.ButtonData.CANCEL_CLOSE);
    private final Map<ButtonType, Runnable> actions = new LinkedHashMap<>();
    private FormSubmitter submitter = (accepted, _) -> accepted.run();
    private ObservableValue<String> problem;
    private Node focus;
    private boolean saved;

    public FormDialog(Window owner, String title) {
        dialog.initOwner(owner);
        dialog.setTitle(title);
        dialog.getDialogPane().getButtonTypes().addAll(save, cancel);
        dialog.getDialogPane().sceneProperty().addListener((_, _, scene) -> {
            if (scene != null) {
                Theme.apply(scene);
            }
        });
    }

    /** A line of explanation above the fields. */
    public void setHint(String text) {
        Label hint = new Label(text);
        hint.setWrapText(true);
        hint.getStyleClass().add("uk-muted");
        content.getChildren().add(0, hint);
    }

    /** Adds a field with its label to the grid. */
    public void addField(String label, Node field) {
        grid.addField(label, field);
    }

    /** Adds a node under the labels' column, aligned with the fields (a check box). */
    public void addUnderLabels(Node node) {
        grid.addUnderLabels(node);
    }

    /** Adds a node of its own below the grid (a button, a note). */
    public void addBelow(Node node) {
        content.getChildren().add(node);
    }

    public void setPreferredWidth(double width) {
        content.setPrefWidth(width);
    }

    /** Keeps Save disabled while the text is not empty, and shows the text as the reason. */
    public void setProblem(ObservableValue<String> problem) {
        this.problem = problem;
    }

    /** What Save does; the default accepts at once. */
    public void setSubmitter(FormSubmitter submitter) {
        this.submitter = submitter;
    }

    /** The field that gets the focus when the dialog opens. */
    public void setInitialFocus(Node field) {
        this.focus = field;
    }

    /** An extra button that closes the dialog and then runs the action (it does not save). */
    public void addAction(String label, Runnable action) {
        ButtonType type = new ButtonType(label, ButtonBar.ButtonData.OTHER);
        dialog.getDialogPane().getButtonTypes().add(dialog.getDialogPane().getButtonTypes().size() - 1, type);
        actions.put(type, action);
    }

    /** Shows the dialog and waits; true when the form was saved. */
    public boolean showAndWait() {
        content.getChildren().addAll(grid, errorSlot);
        dialog.getDialogPane().setContent(content);
        Button saveButton = (Button) dialog.getDialogPane().lookupButton(save);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            event.consume();
            saveButton.setDisable(true);
            errorSlot.getChildren().clear();
            submitter.submit(() -> {
                saveButton.setDisable(false);
                saved = true;
                dialog.setResult(save);
                dialog.close();
            }, message -> {
                saveButton.setDisable(false);
                errorSlot.getChildren().setAll(new Banner(Tone.DANGER, message));
            });
        });
        if (focus != null) {
            dialog.setOnShown(_ -> focus.requestFocus());
        }
        DialogFrame.undecorate(dialog);
        if (problem != null) {
            DialogFrame.requireValid(dialog, save, problem);
        }
        Optional<ButtonType> result = dialog.showAndWait();
        result.map(actions::get).ifPresent(Runnable::run);
        return saved;
    }
}
