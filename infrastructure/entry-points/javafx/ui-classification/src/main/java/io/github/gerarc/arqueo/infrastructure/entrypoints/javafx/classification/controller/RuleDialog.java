package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.controller;

import io.github.gerarc.arqueo.uikit.util.convert.OptionConverter;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRuleDraft;
import io.github.gerarc.arqueo.domain.classification.model.MatchMode;
import io.github.gerarc.arqueo.domain.classification.model.RuleSign;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.CategoryNames;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.ClassificationMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.model.Submitter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.component.atom.AmountField;
import io.github.gerarc.arqueo.uikit.component.atom.DigitsField;
import io.github.gerarc.arqueo.uikit.component.atom.LimitedTextField;
import io.github.gerarc.arqueo.uikit.component.organism.FormDialog;
import javafx.beans.binding.Bindings;
import javafx.scene.control.*;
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
        FormDialog dialog = new FormDialog(owner,
                messages.get(editing ? "classification.rule.title.edit" : "classification.rule.title.add"));
        LimitedTextField pattern = new LimitedTextField(MAX_PATTERN, initial.pattern());
        pattern.setPrefWidth(FIELD_WIDTH);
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
        AmountField minAmount = amountField(initial.minAmount());
        AmountField maxAmount = amountField(initial.maxAmount());
        DigitsField day = new DigitsField(2, initial.dayOfMonth().map(String::valueOf).orElse(""));
        day.setPrefWidth(FIELD_WIDTH / 3.0);
        DigitsField lastDay = new DigitsField(2, initial.lastDayOfMonth().map(String::valueOf).orElse(""));
        lastDay.setPrefWidth(FIELD_WIDTH / 3.0);
        CheckBox enabled = new CheckBox(messages.get("classification.rule.field.enabled"));
        enabled.setSelected(initial.enabled());

        dialog.setHint(messages.get("classification.rule.hint"));
        dialog.addField(messages.get("classification.rule.field.pattern"), pattern);
        dialog.addField(messages.get("classification.rule.field.mode"), mode);
        dialog.addField(messages.get("classification.rule.field.sign"), sign);
        dialog.addField(messages.get("classification.rule.field.type"), type);
        dialog.addField(messages.get("classification.rule.field.category"), category);
        dialog.addField(messages.get("classification.rule.field.minAmount"), minAmount);
        dialog.addField(messages.get("classification.rule.field.maxAmount"), maxAmount);
        dialog.addField(messages.get("classification.rule.field.day"), day);
        dialog.addField(messages.get("classification.rule.field.lastDay"), lastDay);
        dialog.addUnderLabels(enabled);
        Button apply = new Button(messages.get("classification.button.applyNow"));
        apply.setOnAction(event -> applyNow.run());
        dialog.addBelow(apply);
        dialog.setPreferredWidth(FIELD_WIDTH + 140);
        dialog.setInitialFocus(pattern);
        dialog.setProblem(Bindings.createStringBinding(
                () -> problem(pattern.getText(), type.getValue(), category.getValue()),
                pattern.textProperty(), type.valueProperty(), category.valueProperty()));
        // The dialog only closes when the draft was saved; a rejected draft shows its error and stays open.
        dialog.setSubmitter((accepted, rejected) -> submitter.submit(
                new ClassificationRuleDraft(mode.getValue(), pattern.getText(), initial.accountKind(),
                        initial.institution(), sign.getValue(), type.getValue(), category.getValue().map(Category::id),
                        enabled.isSelected(), minAmount.amount(), maxAmount.amount(),
                        number(day), number(lastDay)),
                accepted, rejected));
        dialog.showAndWait();
    }

    private static Optional<Integer> number(DigitsField field) {
        return field.value().isPresent() ? Optional.of(field.value().getAsInt()) : Optional.empty();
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

    private static AmountField amountField(Optional<java.math.BigDecimal> value) {
        AmountField field = new AmountField(value.orElse(null));
        field.setPrefWidth(FIELD_WIDTH / 2.0);
        return field;
    }

    private static <T> StringConverter<T> converter(java.util.function.Function<T, String> text) {
        return new OptionConverter<>(value -> value == null ? "" : text.apply(value));
    }
}
