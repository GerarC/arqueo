package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.controller;

import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.CategoryNames;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import javafx.scene.control.ComboBox;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** The combo boxes the rule and classify dialogs share; an empty choice means "none". */
final class ChoiceBoxes {

    private ChoiceBoxes() {
    }

    /** Every type except UNCLASSIFIED, plus the empty choice, with the given one selected. */
    static ComboBox<Optional<TransactionType>> types(Messages messages, EnumLabels labels,
            Optional<TransactionType> selected) {
        List<Optional<TransactionType>> items = new ArrayList<>();
        items.add(Optional.empty());
        for (TransactionType type : TransactionType.values()) {
            if (type != TransactionType.UNCLASSIFIED) {
                items.add(Optional.of(type));
            }
        }
        ComboBox<Optional<TransactionType>> box = new ComboBox<>();
        box.getItems().setAll(items);
        box.setConverter(new StringConverter<>() {
            @Override
            public String toString(Optional<TransactionType> value) {
                return value == null || value.isEmpty() ? messages.get("classification.choice.none")
                        : labels.transactionType(value.get());
            }

            @Override
            public Optional<TransactionType> fromString(String text) {
                return Optional.empty();
            }
        });
        box.setValue(selected);
        return box;
    }

    /** Every known category, plus the empty choice, with the given one selected. */
    static ComboBox<Optional<Category>> categories(Messages messages, CategoryNames names,
            Optional<UUID> selected) {
        List<Optional<Category>> items = new ArrayList<>();
        items.add(Optional.empty());
        names.all().forEach(category -> items.add(Optional.of(category)));
        ComboBox<Optional<Category>> box = new ComboBox<>();
        box.getItems().setAll(items);
        box.setConverter(new StringConverter<>() {
            @Override
            public String toString(Optional<Category> value) {
                return value == null || value.isEmpty() ? messages.get("classification.choice.none")
                        : names.display(value.get());
            }

            @Override
            public Optional<Category> fromString(String text) {
                return Optional.empty();
            }
        });
        box.setValue(items.stream()
                .filter(item -> item.map(Category::id).equals(selected))
                .findFirst().orElse(Optional.empty()));
        return box;
    }
}
