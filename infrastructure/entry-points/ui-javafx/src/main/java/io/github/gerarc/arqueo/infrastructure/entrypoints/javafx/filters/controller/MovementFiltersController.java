package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller;

import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.DashboardFilter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.MovementExtras;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import java.math.BigDecimal;
import java.util.Set;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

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
    private final VBox root = new VBox(12);
    /** True while the controls are being set from the filter, so that they do not write back. */
    private boolean syncing;

    public MovementFiltersController(Messages messages, EnumLabels labels, DashboardFilter filter) {
        this.filter = filter;

        type.getItems().add(null);
        type.getItems().addAll(TransactionType.values());
        type.setConverter(new StringConverter<>() {
            @Override
            public String toString(TransactionType value) {
                return value == null ? messages.get("movements.filter.allTypes") : labels.transactionType(value);
            }

            @Override
            public TransactionType fromString(String text) {
                return null;
            }
        });
        type.setMaxWidth(Double.MAX_VALUE);
        type.valueProperty().addListener((observable, previous, chosen) -> {
            if (!syncing) {
                filter.typesProperty().set(chosen == null ? Set.of() : Set.of(chosen));
            }
        });

        min.setPromptText(messages.get("movements.filter.min"));
        max.setPromptText(messages.get("movements.filter.max"));
        wire(min, filter.minAmountProperty());
        wire(max, filter.maxAmountProperty());

        anomalies = new CheckBox(messages.get("movements.filter.anomalies"));
        anomalies.selectedProperty().addListener((observable, previous, on) -> {
            if (!syncing) {
                filter.anomaliesOnlyProperty().set(on);
            }
        });
        excludeInternal = new CheckBox(messages.get("movements.filter.excludeInternal"));
        excludeInternal.selectedProperty().addListener((observable, previous, on) -> {
            if (!syncing) {
                filter.excludeInternalProperty().set(on);
            }
        });

        Button clear = new Button(messages.get("movements.filter.clear"));
        clear.setOnAction(event -> filter.setMovementExtras(MovementExtras.none()));

        Label title = new Label(messages.get("movements.filter.title"));
        title.getStyleClass().add("uk-card-title");
        HBox amounts = new HBox(8, min, max);
        HBox.setHgrow(min, Priority.ALWAYS);
        HBox.setHgrow(max, Priority.ALWAYS);
        root.getChildren().addAll(title,
                section(messages.get("movements.filter.type"), type),
                section(messages.get("movements.filter.amount"), amounts),
                excludeInternal, anomalies, clear);
        root.getStyleClass().add("arqueo-movement-filters");

        filter.addChangeListener(this::show);
        show();
    }

    public Region root() {
        return root;
    }

    private static VBox section(String caption, javafx.scene.Node content) {
        Label label = new Label(caption);
        label.getStyleClass().add("uk-muted");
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
