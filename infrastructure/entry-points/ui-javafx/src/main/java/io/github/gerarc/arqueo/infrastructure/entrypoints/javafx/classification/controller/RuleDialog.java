package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.controller;

import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRuleDraft;
import io.github.gerarc.arqueo.domain.classification.model.MatchMode;
import io.github.gerarc.arqueo.domain.classification.model.RuleSign;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.CategoryNames;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.ClassificationMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.model.Submitter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.organism.DialogFrame;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.util.Optional;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.utils.constants.RuleDialogConstants.FIELD_WIDTH;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.utils.constants.RuleDialogConstants.MAX_PATTERN;

/**
 * The add/edit dialog of a rule: pattern, match mode, sign, the type and the category to assign, the enabled flag
 * and an "Apply rules now" button. The window saves the draft; a rejected draft shows its domain error here and the
 * dialog stays open.
 */
final class RuleDialog {

    private final Messages messages;
    private final EnumLabels labels;
    private final CategoryNames names;
    private final ClassificationMapper mapper;

    RuleDialog(Messages messages, EnumLabels labels, CategoryNames names, ClassificationMapper mapper) {
        this.messages = messages;
        this.labels = labels;
        this.names = names;
        this.mapper = mapper;
    }

    void show(Window owner, boolean editing, ClassificationRuleDraft initial, Submitter submitter,
            Runnable applyNow) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(owner);
        dialog.setTitle(messages.get(editing ? "classification.rule.title.edit" : "classification.rule.title.add"));
        ButtonType save = new ButtonType(messages.get("classification.button.save"), ButtonBar.ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType(messages.get("classification.button.cancel"),
                ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(save, cancel);

        TextField pattern = new TextField(initial.pattern());
        pattern.setPrefWidth(FIELD_WIDTH);
        pattern.setTextFormatter(new javafx.scene.control.TextFormatter<String>(change ->
                change.getControlNewText().length() <= MAX_PATTERN ? change : null));
        ComboBox<MatchMode> mode = new ComboBox<>();
        mode.getItems().setAll(MatchMode.values());
        mode.setConverter(converter(mapper::mode));
        mode.setValue(initial.matchMode());
        ComboBox<RuleSign> sign = new ComboBox<>();
        sign.getItems().setAll(RuleSign.values());
        sign.setConverter(converter(mapper::sign));
        sign.setValue(initial.sign());
        ComboBox<Optional<TransactionType>> type = ChoiceBoxes.types(messages, labels, initial.type());
        ComboBox<Optional<Category>> category = ChoiceBoxes.categories(messages, names, initial.categoryId());
        TextField minAmount = amountField(initial.minAmount());
        TextField maxAmount = amountField(initial.maxAmount());
        TextField day = new TextField(initial.dayOfMonth().map(String::valueOf).orElse(""));
        day.setPrefWidth(FIELD_WIDTH / 3.0);
        day.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("\\d{0,2}") ? change : null));
        CheckBox enabled = new CheckBox(messages.get("classification.rule.field.enabled"));
        enabled.setSelected(initial.enabled());
        VBox errorSlot = new VBox();

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(8);
        grid.setPadding(new Insets(8, 0, 0, 0));
        grid.addRow(0, new Label(messages.get("classification.rule.field.pattern")), pattern);
        grid.addRow(1, new Label(messages.get("classification.rule.field.mode")), mode);
        grid.addRow(2, new Label(messages.get("classification.rule.field.sign")), sign);
        grid.addRow(3, new Label(messages.get("classification.rule.field.type")), type);
        grid.addRow(4, new Label(messages.get("classification.rule.field.category")), category);
        grid.addRow(5, new Label(messages.get("classification.rule.field.minAmount")), minAmount);
        grid.addRow(6, new Label(messages.get("classification.rule.field.maxAmount")), maxAmount);
        grid.addRow(7, new Label(messages.get("classification.rule.field.day")), day);
        grid.add(enabled, 1, 8);
        Label hint = new Label(messages.get("classification.rule.hint"));
        hint.setWrapText(true);
        hint.getStyleClass().add("uk-muted");
        Button apply = new Button(messages.get("classification.button.applyNow"));
        apply.setOnAction(event -> applyNow.run());
        VBox content = new VBox(8, hint, grid, errorSlot, apply);
        content.setPrefWidth(FIELD_WIDTH + 140);
        dialog.getDialogPane().setContent(content);

        // The dialog only closes when the draft was saved; a rejected draft shows its error and stays open.
        Button saveButton = (Button) dialog.getDialogPane().lookupButton(save);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            event.consume();
            saveButton.setDisable(true);
            errorSlot.getChildren().clear();
            ClassificationRuleDraft draft = new ClassificationRuleDraft(mode.getValue(), pattern.getText(),
                    initial.accountKind(), initial.institution(), sign.getValue(), type.getValue(),
                    category.getValue().map(Category::id), enabled.isSelected(), parseAmount(minAmount.getText()),
                    parseAmount(maxAmount.getText()), parseDay(day.getText()));
            submitter.submit(draft,
                    () -> {
                        saveButton.setDisable(false);
                        dialog.setResult(save);
                        dialog.close();
                    },
                    message -> {
                        saveButton.setDisable(false);
                        errorSlot.getChildren().setAll(new Banner(Tone.DANGER, message));
                    });
        });
        dialog.setOnShown(event -> pattern.requestFocus());
        DialogFrame.undecorate(dialog);
        DialogFrame.requireValid(dialog, save, Bindings.createStringBinding(
                () -> problem(pattern.getText(), type.getValue(), category.getValue()),
                pattern.textProperty(), type.valueProperty(), category.valueProperty()));
        dialog.showAndWait();
    }

    /** Why the draft cannot be saved yet, or null when it can: a pattern and a type or a category are needed. */
    private String problem(String pattern, Optional<TransactionType> type, Optional<Category> category) {
        if (pattern == null || pattern.isBlank()) {
            return messages.get("classification.rule.problem.pattern");
        }
        if (type.isEmpty() && category.isEmpty()) {
            return messages.get("classification.rule.problem.target");
        }
        return null;
    }

    private static TextField amountField(Optional<java.math.BigDecimal> value) {
        TextField field = new TextField(value.map(java.math.BigDecimal::toPlainString).orElse(""));
        field.setPrefWidth(FIELD_WIDTH / 2.0);
        field.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("\\d{0,15}([.]\\d{0,4})?") ? change : null));
        return field;
    }

    /** A blank or incomplete number means no condition. */
    private static Optional<java.math.BigDecimal> parseAmount(String text) {
        try {
            return text == null || text.isBlank() ? Optional.empty() : Optional.of(new java.math.BigDecimal(text.trim()));
        } catch (NumberFormatException _) {
            return Optional.empty();
        }
    }

    private static Optional<Integer> parseDay(String text) {
        return text == null || text.isBlank() ? Optional.empty() : Optional.of(Integer.parseInt(text.trim()));
    }

    private static <T> StringConverter<T> converter(java.util.function.Function<T, String> text) {
        return new StringConverter<>() {
            @Override
            public String toString(T value) {
                return value == null ? "" : text.apply(value);
            }

            @Override
            public T fromString(String string) {
                return null;
            }
        };
    }
}
