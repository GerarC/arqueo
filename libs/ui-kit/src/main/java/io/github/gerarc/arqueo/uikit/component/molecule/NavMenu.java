package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.component.molecule.utils.ToggleGroupHeading;
import io.github.gerarc.arqueo.uikit.component.molecule.utils.NavEntry;
import io.github.gerarc.arqueo.uikit.component.molecule.utils.SingleSelection;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.NavMenuConstants.BADGE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.NavMenuConstants.BADGE_SEPARATOR;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.NavMenuConstants.ICON_SIZE;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.NavMenuConstants.ITEM_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.NavMenuConstants.LABEL_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.NavMenuConstants.SEPARATOR_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.NavMenuConstants.STYLE_CLASS;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * A vertical list of full-width flat items, exactly one selected (also when the menu is built empty and filled later),
 * each with an optional icon and badge text. Items can be added, removed and disabled later, and headings and separators
 * can group them. The arrow keys, Home and End move the selection; screen readers read an item as its label plus its
 * badge. Removing the selected item selects the first one.
 */
public final class NavMenu<T> extends VBox {

    private final ObjectProperty<T> selected = new SimpleObjectProperty<>(this, "selected");
    private final SingleSelection<T> selection = new SingleSelection<>(selected);
    private final Map<T, NavEntry> entries = new HashMap<>();
    private final Function<T, String> label;
    /** The heading each item was added under; items added before any heading have none. */
    private final Map<T, ToggleGroupHeading> groups = new HashMap<>();
    private ToggleGroupHeading lastHeading;

    public NavMenu(List<T> items, Function<T, String> label) {
        this.label = label;
        getStyleClass().add(STYLE_CLASS);
        items.forEach(this::add);
        selected.addListener((observable, previous, chosen) -> {
            ToggleGroupHeading group = groups.get(chosen);
            if (group != null) {
                group.open(true);
            }
        });
        addEventFilter(KeyEvent.KEY_PRESSED, this::onKey);
    }

    /** Adds an item at the end; nothing when it is listed already. The first item added becomes the selected one. */
    public void add(T item) {
        if (entries.containsKey(item)) {
            return;
        }
        ToggleButton button = new ToggleButton();
        button.getStyleClass().add(ITEM_CLASS);
        button.setMaxWidth(Double.MAX_VALUE);
        StackPane iconSlot = new StackPane();
        iconSlot.setVisible(false);
        iconSlot.setManaged(false);
        Label text = new Label(label.apply(item));
        text.getStyleClass().add(LABEL_CLASS);
        Label badge = new Label();
        badge.getStyleClass().add(BADGE_CLASS);
        badge.setVisible(false);
        badge.setManaged(false);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox row = new HBox(S, iconSlot, text, spacer, badge);
        row.setAlignment(Pos.CENTER_LEFT);
        button.setGraphic(row);
        button.setAccessibleText(text.getText());
        NavEntry entry = new NavEntry(button, text, badge, iconSlot);
        entries.put(item, entry);
        selection.add(button, item);
        getChildren().add(button);
        if (lastHeading != null) {
            groups.put(item, lastHeading);
            lastHeading.add(button);
        }
        if (selected.get() == null) {
            selected.set(item);
        }
    }

    /**
     * Adds a heading that starts a group: the items added after it fold under it. A group starts folded and opens by
     * itself when one of its items is selected.
     */
    public void addHeading(String text) {
        lastHeading = new ToggleGroupHeading(text);
        getChildren().add(lastHeading.button());
    }

    /** Adds a thin rule between two groups of items. */
    public void addSeparator() {
        Separator separator = new Separator();
        separator.getStyleClass().add(SEPARATOR_CLASS);
        getChildren().add(separator);
    }

    /** Removes an item; when it was selected, the first item is selected instead. */
    public void remove(T item) {
        NavEntry entry = entries.remove(item);
        if (entry == null) {
            return;
        }
        boolean wasSelected = item.equals(selected.get());
        selection.remove(entry.button());
        getChildren().remove(entry.button());
        if (wasSelected) {
            selected.set(selection.first());
        }
    }

    public ObjectProperty<T> selectedProperty() {
        return selected;
    }

    public T getSelected() {
        return selected.get();
    }

    public void select(T item) {
        selected.set(item);
    }

    /** Shows {@code text} as the item's badge; null or blank hides it. */
    public void setBadge(T item, String text) {
        NavEntry entry = entries.get(item);
        if (entry == null) {
            return;
        }
        boolean shown = text != null && !text.isBlank();
        entry.badge().setText(shown ? text : "");
        entry.badge().setVisible(shown);
        entry.badge().setManaged(shown);
        entry.button().setAccessibleText(shown ? entry.text().getText() + BADGE_SEPARATOR + text : entry.text().getText());
    }

    /** Shows an icon before the item's label (null removes it). */
    public void setIcon(T item, Icon icon) {
        NavEntry entry = entries.get(item);
        if (entry == null) {
            return;
        }
        entry.iconSlot().getChildren().setAll(icon == null ? List.of() : List.of(icon.node(ICON_SIZE)));
        entry.iconSlot().setVisible(icon != null);
        entry.iconSlot().setManaged(icon != null);
    }

    /** A disabled item stays listed but cannot be chosen, and the arrow keys skip it. */
    public void setItemDisabled(T item, boolean disabled) {
        NavEntry entry = entries.get(item);
        if (entry != null) {
            entry.button().setDisable(disabled);
        }
    }

    private void onKey(KeyEvent event) {
        List<ToggleButton> enabled = getChildren().stream()
                .filter(ToggleButton.class::isInstance)
                .map(ToggleButton.class::cast)
                .filter(button -> !button.isDisable() && button.isVisible())
                .toList();
        if (enabled.isEmpty()) {
            return;
        }
        int at = enabled.indexOf(getScene() == null ? null : getScene().getFocusOwner());
        KeyCode code = event.getCode();
        int target = switch (code) {
            case DOWN -> Math.min(at + 1, enabled.size() - 1);
            case UP -> Math.max(at - 1, 0);
            case HOME -> 0;
            case END -> enabled.size() - 1;
            default -> -1;
        };
        if (target < 0) {
            return;
        }
        ToggleButton button = enabled.get(target);
        button.requestFocus();
        @SuppressWarnings("unchecked")
        T item = (T) button.getUserData();
        selected.set(item);
        event.consume();
    }
}
