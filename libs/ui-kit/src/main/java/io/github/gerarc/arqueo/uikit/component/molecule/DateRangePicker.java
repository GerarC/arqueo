package io.github.gerarc.arqueo.uikit.component.molecule;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.Button;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.util.Callback;

import java.time.LocalDate;

/** Two date pickers (from, to) with optional bounds and a clear button; all texts are supplied by the caller. */
public final class DateRangePicker extends HBox {

    private final DatePicker fromPicker = new DatePicker();
    private final DatePicker toPicker = new DatePicker();
    private final ObjectProperty<LocalDate> min = new SimpleObjectProperty<>(this, "min");
    private final ObjectProperty<LocalDate> max = new SimpleObjectProperty<>(this, "max");

    public DateRangePicker(String fromPrompt, String toPrompt, String clearTooltip) {
        getStyleClass().add("uk-date-range");
        fromPicker.setPromptText(fromPrompt);
        toPicker.setPromptText(toPrompt);
        Button clear = new Button("×");
        clear.setTooltip(new Tooltip(clearTooltip));
        clear.getStyleClass().add("uk-icon-button");
        clear.setOnAction(event -> clear());
        getChildren().addAll(fromPicker, toPicker, clear);
        min.addListener((observable, previous, current) -> restrictDays());
        max.addListener((observable, previous, current) -> restrictDays());
        restrictDays();
    }

    public ObjectProperty<LocalDate> fromProperty() {
        return fromPicker.valueProperty();
    }

    public ObjectProperty<LocalDate> toProperty() {
        return toPicker.valueProperty();
    }

    /** Earliest selectable day, or null for no bound. */
    public ObjectProperty<LocalDate> minProperty() {
        return min;
    }

    /** Latest selectable day, or null for no bound. */
    public ObjectProperty<LocalDate> maxProperty() {
        return max;
    }

    public void clear() {
        fromPicker.setValue(null);
        toPicker.setValue(null);
    }

    private void restrictDays() {
        Callback<DatePicker, DateCell> factory = picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                boolean outside = item != null && ((min.get() != null && item.isBefore(min.get()))
                        || (max.get() != null && item.isAfter(max.get())));
                setDisable(empty || outside);
            }
        };
        fromPicker.setDayCellFactory(factory);
        toPicker.setDayCellFactory(factory);
    }
}
