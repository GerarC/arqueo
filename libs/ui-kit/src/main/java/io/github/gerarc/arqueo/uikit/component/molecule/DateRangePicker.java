package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.component.atom.IconButton;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.uikit.component.molecule.utils.DateRangePreset;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import io.github.gerarc.arqueo.uikit.util.text.KitText;
import io.github.gerarc.arqueo.uikit.util.text.KitTexts;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Pos;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

import java.time.LocalDate;
import java.util.List;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.DateRangePickerConstants.CLEAR_ICON_SIZE;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.DateRangePickerConstants.INVALID;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.DateRangePickerConstants.MESSAGE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.DateRangePickerConstants.PICKER_COLUMNS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.DateRangePickerConstants.ROW_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.DateRangePickerConstants.STYLE_CLASS;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.XS;

/**
 * Two date pickers (from, to) side by side with optional bounds, under them a menu of quick ranges (this month, this year...) and a clear
 * button that is enabled only when there is something to clear. A day after the chosen "to" cannot be picked as
 * "from" and the other way round; if typed dates still end up in the wrong order the control is marked
 * {@code :invalid} and says so. Choosing "from" with the mouse opens "to". The prompts and the tooltip are supplied
 * by the caller; the other texts come from {@code KitTexts}.
 */
public final class DateRangePicker extends VBox {

    private final DatePicker fromPicker = new DatePicker();
    private final DatePicker toPicker = new DatePicker();
    private final ObjectProperty<LocalDate> min = new SimpleObjectProperty<>(this, "min");
    private final ObjectProperty<LocalDate> max = new SimpleObjectProperty<>(this, "max");
    private final MutedLabel message = new MutedLabel(KitTexts.get(KitText.RANGE_ORDER), true);

    public DateRangePicker(String fromPrompt, String toPrompt, String clearTooltip) {
        super(XS);
        getStyleClass().add(STYLE_CLASS);
        fromPicker.setPromptText(fromPrompt);
        toPicker.setPromptText(toPrompt);
        IconButton clear = new IconButton(Icon.CLOSE, clearTooltip, CLEAR_ICON_SIZE);
        clear.setOnAction(event -> clear());
        clear.disableProperty().bind(Bindings.createBooleanBinding(
                () -> fromPicker.getValue() == null && toPicker.getValue() == null,
                fromPicker.valueProperty(), toPicker.valueProperty()));
        for (DatePicker picker : List.of(fromPicker, toPicker)) {
            // Narrow enough for a side panel, and both share the width.
            picker.getEditor().setPrefColumnCount(PICKER_COLUMNS);
            picker.setMinWidth(0);
            picker.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(picker, Priority.ALWAYS);
        }
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox row = new HBox(S, fromPicker, toPicker);
        row.getStyleClass().add(ROW_CLASS);
        row.setAlignment(Pos.CENTER_LEFT);
        HBox tools = new HBox(S, presets(), spacer, clear);
        tools.setAlignment(Pos.CENTER_LEFT);
        message.getStyleClass().add(MESSAGE_CLASS);
        message.setVisible(false);
        message.setManaged(false);
        getChildren().addAll(row, tools, message);
        min.addListener((observable, previous, current) -> restrictDays());
        max.addListener((observable, previous, current) -> restrictDays());
        fromPicker.valueProperty().addListener(observable -> checkOrder());
        toPicker.valueProperty().addListener(observable -> checkOrder());
        fromPicker.setOnAction(event -> {
            // Only a pick in the open calendar moves on to "to"; setting the value from code does not.
            if (fromPicker.isShowing() && fromPicker.getValue() != null && toPicker.getValue() == null) {
                Platform.runLater(toPicker::show);
            }
        });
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

    /** Sets the range of a quick range as seen from {@code today}, kept inside the bounds. */
    public void apply(DateRangePreset preset, LocalDate today) {
        LocalDate[] range = preset.range(today);
        LocalDate from = range[0];
        LocalDate to = range[1];
        if (min.get() != null && from.isBefore(min.get())) {
            from = min.get();
        }
        if (max.get() != null && to.isAfter(max.get())) {
            to = max.get();
        }
        toPicker.setValue(to);
        fromPicker.setValue(from);
    }

    private MenuButton presets() {
        MenuButton menu = new MenuButton(KitTexts.get(KitText.RANGE_PRESETS));
        for (DateRangePreset preset : DateRangePreset.values()) {
            MenuItem item = new MenuItem(KitTexts.get(preset.label()));
            item.setOnAction(event -> apply(preset, LocalDate.now()));
            menu.getItems().add(item);
        }
        return menu;
    }

    private void checkOrder() {
        LocalDate from = fromPicker.getValue();
        LocalDate to = toPicker.getValue();
        boolean wrong = from != null && to != null && from.isAfter(to);
        pseudoClassStateChanged(INVALID, wrong);
        message.setVisible(wrong);
        message.setManaged(wrong);
    }

    private void restrictDays() {
        fromPicker.setDayCellFactory(boundedCells(true));
        toPicker.setDayCellFactory(boundedCells(false));
    }

    /** Day cells that are disabled outside the bounds and on the wrong side of the other picker. */
    private Callback<DatePicker, DateCell> boundedCells(boolean forFrom) {
        return picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                LocalDate other = forFrom ? toPicker.getValue() : fromPicker.getValue();
                boolean outside = item != null && ((min.get() != null && item.isBefore(min.get()))
                        || (max.get() != null && item.isAfter(max.get()))
                        || (other != null && (forFrom ? item.isAfter(other) : item.isBefore(other))));
                setDisable(empty || outside);
            }
        };
    }
}
