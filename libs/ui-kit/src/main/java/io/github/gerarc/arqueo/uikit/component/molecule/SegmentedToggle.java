package io.github.gerarc.arqueo.uikit.component.molecule;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;

import java.util.List;
import java.util.function.Function;

/** A row of mutually exclusive buttons (one always selected); items are shown with a caller-supplied label. */
public final class SegmentedToggle<T> extends HBox {

    private final ObjectProperty<T> selected = new SimpleObjectProperty<>(this, "selected");
    private final ToggleGroup group = new ToggleGroup();
    private boolean clearing;

    public SegmentedToggle(List<T> items, Function<T, String> label) {
        getStyleClass().add("uk-segmented");
        for (T item : items) {
            ToggleButton button = new ToggleButton(label.apply(item));
            button.setUserData(item);
            button.setToggleGroup(group);
            getChildren().add(button);
        }
        group.selectedToggleProperty().addListener((observable, previous, current) -> {
            if (current == null) {
                // Never leave the control without a selection (unless asked): put the previous one back.
                if (previous != null && !clearing) {
                    group.selectToggle(previous);
                }
                return;
            }
            @SuppressWarnings("unchecked")
            T item = (T) current.getUserData();
            selected.set(item);
        });
        selected.addListener((observable, previous, current) -> group.getToggles().stream()
                .filter(toggle -> toggle.getUserData().equals(current))
                .findFirst()
                .ifPresent(group::selectToggle));
        if (!items.isEmpty()) {
            selected.set(items.get(0));
        }
    }

    public ObjectProperty<T> selectedProperty() {
        return selected;
    }

    /** Shows no segment as chosen (the value stands for something no segment names); a click selects one again. */
    public void clearSelection() {
        clearing = true;
        try {
            group.selectToggle(null);
            selected.set(null);
        } finally {
            clearing = false;
        }
    }

    public T getSelected() {
        return selected.get();
    }

    public void setSelected(T item) {
        selected.set(item);
    }
}
