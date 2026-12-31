package io.github.gerarc.arqueo.uikit.component.molecule;

import javafx.scene.layout.Region;
import io.github.gerarc.arqueo.uikit.component.molecule.utils.SingleSelection;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.SegmentedToggleConstants.ICON_SIZE;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.SegmentedToggleConstants.STYLE_CLASS;

/**
 * A row of mutually exclusive buttons (one always selected); items are shown with a caller-supplied label. A segment
 * can later get an icon, a tooltip or be disabled.
 */
public final class SegmentedToggle<T> extends HBox {

    private final ObjectProperty<T> selected = new SimpleObjectProperty<>(this, "selected");
    private final SingleSelection<T> selection = new SingleSelection<>(selected);
    private final Map<T, ToggleButton> buttons = new HashMap<>();

    public SegmentedToggle(List<T> items, Function<T, String> label) {
        getStyleClass().add(STYLE_CLASS);
        for (T item : items) {
            ToggleButton button = new ToggleButton(label.apply(item));
            // When the segments do not fit, their text takes a second line instead of being cut.
            button.setWrapText(true);
            button.setMinHeight(Region.USE_PREF_SIZE);
            button.setMaxHeight(Double.MAX_VALUE);
            selection.add(button, item);
            buttons.put(item, button);
            getChildren().add(button);
        }
        if (!items.isEmpty()) {
            selected.set(items.getFirst());
        }
    }

    public ObjectProperty<T> selectedProperty() {
        return selected;
    }

    /** Shows no segment as chosen (the value stands for something no segment names); a click selects one again. */
    public void clearSelection() {
        selection.clear();
        selected.set(null);
    }

    public T getSelected() {
        return selected.get();
    }

    public void setSelected(T item) {
        selected.set(item);
    }

    /** Shows an icon before the segment's label (null removes it). */
    public void setIcon(T item, Icon icon) {
        ToggleButton button = buttons.get(item);
        if (button != null) {
            button.setGraphic(icon == null ? null : icon.node(ICON_SIZE));
        }
    }

    /** Explains the segment in a tooltip (null removes it). */
    public void setTooltip(T item, String text) {
        ToggleButton button = buttons.get(item);
        if (button != null) {
            button.setTooltip(text == null ? null : QuickTooltip.create(text));
        }
    }

    /** A disabled segment stays visible but cannot be chosen. */
    public void setItemDisabled(T item, boolean disabled) {
        ToggleButton button = buttons.get(item);
        if (button != null) {
            button.setDisable(disabled);
        }
    }
}
