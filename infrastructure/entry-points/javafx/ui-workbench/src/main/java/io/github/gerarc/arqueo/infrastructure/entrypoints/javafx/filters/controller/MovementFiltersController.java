package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller;

import java.util.Optional;
import java.util.List;
import java.util.ArrayList;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.CategoryNames;
import io.github.gerarc.arqueo.domain.movement.model.CategorySelection;
import io.github.gerarc.arqueo.uikit.component.atom.TextButton;
import io.github.gerarc.arqueo.uikit.util.convert.OptionConverter;
import io.github.gerarc.arqueo.uikit.component.atom.CardTitle;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.DashboardFilter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.MovementExtras;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.util.Set;

/**
 * The part of the filters panel that only the movements tables obey: the type, a range of absolute amounts, dropping
 * the internal transfers and keeping only the anomalies. It edits the {@link DashboardFilter} and shows its state, so a
 * chip that removes a filter is reflected here.
 */
public final class MovementFiltersController {

    private final DashboardFilter filter;
    private final ComboBox<TransactionType> type = new ComboBox<>();
    private final TextField min = new TextField();
    private final TextField max = new TextField();
    private final CheckBox anomalies;
    private final CheckBox excludeInternal;
    private final ComboBox<CategorySelection> category = new ComboBox<>();
    private final VBox root = new VBox(12);
    /** True while the controls are being set from the filter, so that they do not write back. */
    private boolean syncing;

    public MovementFiltersController(Messages messages, EnumLabels labels, CategoryNames categories,
            DashboardFilter filter) {
        this.filter = filter;

        type.getItems().add(null);
        type.getItems().addAll(TransactionType.values());
        type.setConverter(new OptionConverter<>(value -> value == null ? messages.get("movements.filter.allTypes") : labels.transactionType(value)));
        type.setMaxWidth(Double.MAX_VALUE);
        type.valueProperty().addListener((observable, previous, chosen) -> {
            if (!syncing) {
                filter.typesProperty().set(chosen == null ? Set.of() : Set.of(chosen));
            }
        });

        category.setConverter(new OptionConverter<>(value -> value == null
                ? messages.get("movements.filter.allCategories") : categories.text(value.categoryId())));
        category.setMaxWidth(Double.MAX_VALUE);
        // Read when opened: categories can be added at any time.
        category.setOnShowing(event -> fill(categories));
        category.valueProperty().addListener((observable, previous, chosen) -> {
            if (!syncing) {
                filter.categoryProperty().set(chosen);
            }
        });

        min.setPromptText(messages.get("movements.filter.min"));
        max.setPromptText(messages.get("movements.filter.max"));
        wire(min, filter.minAmountProperty());
        wire(max, filter.maxAmountProperty());

        anomalies = new CheckBox(messages.get("movements.filter.anomalies"));
        anomalies.setWrapText(true);
        anomalies.selectedProperty().addListener((observable, previous, on) -> {
            if (!syncing) {
                filter.anomaliesOnlyProperty().set(on);
            }
        });
        excludeInternal = new CheckBox(messages.get("movements.filter.excludeInternal"));
        excludeInternal.setWrapText(true);
        excludeInternal.selectedProperty().addListener((observable, previous, on) -> {
            if (!syncing) {
                filter.excludeInternalProperty().set(on);
            }
        });

        TextButton clear = new TextButton(messages.get("movements.filter.clear"),
                () -> filter.setMovementExtras(MovementExtras.none()));

        Label title = new CardTitle(messages.get("movements.filter.title"));
        HBox amounts = new HBox(8, min, max);
        HBox.setHgrow(min, Priority.ALWAYS);
        HBox.setHgrow(max, Priority.ALWAYS);
        root.getChildren().addAll(title,
                section(messages.get("movements.filter.type"), type),
                section(messages.get("movements.filter.category"), category),
                section(messages.get("movements.filter.amount"), amounts),
                excludeInternal, anomalies, clear);
        root.getStyleClass().add("arqueo-movement-filters");

        filter.addChangeListener(this::show);
        show();
    }

    public Region root() {
        return root;
    }

    private void fill(CategoryNames categories) {
        List<CategorySelection> options = new ArrayList<>();
        options.add(null);
        options.add(new CategorySelection(Optional.empty()));
        categories.all().forEach(found -> options.add(new CategorySelection(Optional.of(found.id()))));
        syncing = true;
        try {
            category.getItems().setAll(options);
            category.setValue(filter.categoryProperty().get());
        } finally {
            syncing = false;
        }
    }

    private static VBox section(String caption, javafx.scene.Node content) {
        Label label = new MutedLabel(caption);
        return new VBox(4, label, content);
    }

    /** Takes the amount when the user confirms it (Enter or leaving the field); a text that is not a number is dropped. */
    private void wire(TextField field, javafx.beans.property.ObjectProperty<BigDecimal> property) {
        Runnable commit = () -> {
            if (syncing) {
                return;
            }
            property.set(parse(field.getText()));
            show();
        };
        field.setOnAction(event -> commit.run());
        field.focusedProperty().addListener((observable, previous, focused) -> {
            if (!focused) {
                commit.run();
            }
        });
    }

    private static BigDecimal parse(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            BigDecimal value = new BigDecimal(text.strip().replace(",", ".").replace(" ", ""));
            return value.signum() < 0 ? value.negate() : value;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void show() {
        syncing = true;
        try {
            Set<TransactionType> types = filter.typesProperty().get();
            type.setValue(types.size() == 1 ? types.iterator().next() : null);
            category.setValue(filter.categoryProperty().get());
            min.setText(filter.minAmountProperty().get() == null ? ""
                    : filter.minAmountProperty().get().stripTrailingZeros().toPlainString());
            max.setText(filter.maxAmountProperty().get() == null ? ""
                    : filter.maxAmountProperty().get().stripTrailingZeros().toPlainString());
            anomalies.setSelected(filter.anomaliesOnlyProperty().get());
            excludeInternal.setSelected(filter.excludeInternalProperty().get());
        } finally {
            syncing = false;
        }
    }
}
