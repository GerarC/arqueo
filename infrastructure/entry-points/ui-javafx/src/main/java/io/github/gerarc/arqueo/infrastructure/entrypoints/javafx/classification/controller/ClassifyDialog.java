package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.controller;

import io.github.gerarc.arqueo.uikit.component.organism.DialogFrame;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.ClassifyMovementCommand;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.CategoryNames;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel.UnclassifiedVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import java.util.Optional;
import javafx.geometry.Insets;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/** The "Classify..." dialog of one movement: pick a type and/or a category, or clear the manual classification. */
final class ClassifyDialog {

    private final Messages messages;
    private final EnumLabels labels;
    private final CategoryNames names;

    ClassifyDialog(Messages messages, EnumLabels labels, CategoryNames names) {
        this.messages = messages;
        this.labels = labels;
        this.names = names;
    }

    /** Empty when cancelled; a command with no type and no category when the user chose to clear. */
    Optional<ClassifyMovementCommand> show(Window owner, UnclassifiedVm row) {
        Dialog<ClassifyMovementCommand> dialog = new Dialog<>();
        dialog.initOwner(owner);
        dialog.setTitle(messages.get("classification.classify.title"));
        dialog.setHeaderText(row.description());
        ButtonType save = new ButtonType(messages.get("classification.button.save"), ButtonBar.ButtonData.OK_DONE);
        ButtonType clear = new ButtonType(messages.get("classification.button.clear"),
                ButtonBar.ButtonData.OTHER);
        ButtonType cancel = new ButtonType(messages.get("classification.button.cancel"),
                ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(save, clear, cancel);

        ComboBox<Optional<TransactionType>> type = ChoiceBoxes.types(messages, labels, Optional.empty());
        ComboBox<Optional<Category>> category = ChoiceBoxes.categories(messages, names, Optional.empty());
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(8);
        grid.addRow(0, new Label(messages.get("classification.rule.field.type")), type);
        grid.addRow(1, new Label(messages.get("classification.rule.field.category")), category);
        Label hint = new Label(messages.get("classification.classify.hint"));
        hint.setWrapText(true);
        hint.getStyleClass().add("uk-muted");
        VBox content = new VBox(8, hint, grid);
        content.setPadding(new Insets(8, 0, 0, 0));
        dialog.getDialogPane().setContent(content);
        dialog.setResultConverter(button -> {
            if (button == save) {
                return new ClassifyMovementCommand(row.movementId(), type.getValue(),
                        category.getValue().map(Category::id));
            }
            if (button == clear) {
                return new ClassifyMovementCommand(row.movementId(), Optional.empty(), Optional.empty());
            }
            return null;
        });
        DialogFrame.undecorate(dialog);
        return dialog.showAndWait();
    }
}
