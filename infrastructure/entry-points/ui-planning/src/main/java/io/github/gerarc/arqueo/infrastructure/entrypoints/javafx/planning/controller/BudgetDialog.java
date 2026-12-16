package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.controller;

import io.github.gerarc.arqueo.domain.planning.model.SaveBudgetCommand;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel.CategoryOptionVm;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.organism.DialogFrame;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * The add/edit dialog of a budget: an expense category and its monthly cap. The tab saves the command; a rejected
 * command shows its error here and the dialog stays open.
 */
final class BudgetDialog {

    private static final double FIELD_WIDTH = 280;
    private static final String AMOUNT_PATTERN = "\\d{0,15}([.]\\d{0,2})?";

    /** Saves a command; calls {@code done} on success or {@code fail} with the text of the error. */
    @FunctionalInterface
    interface Saver {
        void save(SaveBudgetCommand command, Runnable done, Consumer<String> fail);
    }

    private final Messages messages;

    BudgetDialog(Messages messages) {
        this.messages = messages;
    }

    /**
     * @param category the category chosen at the start; empty for a new budget (any expense category)
     * @param cap      the current cap when editing, or empty
     */
    void show(Window owner, Currency currency, List<CategoryOptionVm> categories, Optional<UUID> category,
            Optional<BigDecimal> cap, Saver saver) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(owner);
        dialog.setTitle(messages.get(category.isPresent() ? "planning.budget.title.edit"
                : "planning.budget.title.add"));
        ButtonType save = new ButtonType(messages.get("classification.button.save"), ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType(messages.get("classification.button.cancel"),
                ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(save, cancel);

        ComboBox<CategoryOptionVm> box = new ComboBox<>();
        box.getItems().setAll(categories);
        box.setConverter(new StringConverter<>() {
            @Override
            public String toString(CategoryOptionVm option) {
                return option == null ? "" : option.label();
            }

            @Override
            public CategoryOptionVm fromString(String text) {
                return null;
            }
        });
        category.flatMap(id -> categories.stream().filter(option -> option.id().equals(id)).findFirst())
                .ifPresent(box::setValue);
        box.setDisable(category.isPresent());
        TextField amount = new TextField(cap.map(BigDecimal::toPlainString).orElse(""));
        amount.setPrefWidth(FIELD_WIDTH);
        amount.setTextFormatter(new TextFormatter<String>(
                change -> change.getControlNewText().matches(AMOUNT_PATTERN) ? change : null));
        VBox errorSlot = new VBox();

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(8);
        grid.setPadding(new Insets(8, 0, 0, 0));
        grid.addRow(0, new Label(messages.get("planning.budget.field.category")), box);
        grid.addRow(1, new Label(messages.get("planning.budget.field.cap", currency.getCurrencyCode())), amount);
        Label hint = new Label(messages.get("planning.budget.hint"));
        hint.setWrapText(true);
        hint.getStyleClass().add("uk-muted");
        VBox content = new VBox(8, hint, grid, errorSlot);
        content.setPrefWidth(FIELD_WIDTH + 140);
        dialog.getDialogPane().setContent(content);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(save);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            event.consume();
            saveButton.setDisable(true);
            errorSlot.getChildren().clear();
            SaveBudgetCommand command = new SaveBudgetCommand(box.getValue().id(),
                    new Money(new BigDecimal(amount.getText().trim()), currency));
            saver.save(command, () -> {
                saveButton.setDisable(false);
                dialog.setResult(save);
                dialog.close();
            }, message -> {
                saveButton.setDisable(false);
                errorSlot.getChildren().setAll(new Banner(Tone.DANGER, message));
            });
        });
        DialogFrame.undecorate(dialog);
        DialogFrame.requireValid(dialog, save, Bindings.createStringBinding(
                () -> problem(box.getValue(), amount.getText()), box.valueProperty(), amount.textProperty()));
        dialog.showAndWait();
    }

    /** Why the budget cannot be saved yet, or null when it can. */
    private String problem(CategoryOptionVm category, String amount) {
        if (category == null) {
            return messages.get("planning.budget.problem.category");
        }
        if (amount == null || amount.isBlank() || !amount.matches("\\d+([.]\\d+)?")
                || new BigDecimal(amount).signum() <= 0) {
            return messages.get("planning.budget.problem.cap");
        }
        return null;
    }
}
