package io.github.gerarc.arqueo.uikit.component.molecule;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** A vertical list of full-width flat items, exactly one selected, each with an optional badge text. */
public final class NavMenu<T> extends VBox {

    private final ObjectProperty<T> selected = new SimpleObjectProperty<>(this, "selected");
    private final ToggleGroup group = new ToggleGroup();
    private final Map<T, Label> badges = new HashMap<>();

    public NavMenu(List<T> items, Function<T, String> label) {
        getStyleClass().add("uk-nav-menu");
        for (T item : items) {
            ToggleButton button = new ToggleButton();
            button.getStyleClass().add("uk-nav-item");
            button.setUserData(item);
            button.setToggleGroup(group);
            button.setMaxWidth(Double.MAX_VALUE);
            Label text = new Label(label.apply(item));
            text.getStyleClass().add("uk-nav-label");
            Label badge = new Label();
            badge.getStyleClass().add("uk-nav-badge");
            badge.setVisible(false);
            badge.setManaged(false);
            badges.put(item, badge);
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            HBox row = new HBox(8, text, spacer, badge);
            row.setAlignment(Pos.CENTER_LEFT);
            button.setGraphic(row);
            getChildren().add(button);
        }
        group.selectedToggleProperty().addListener((observable, previous, current) -> {
            if (current == null) {
                // Never leave the menu without a selection: put the previous one back.
                if (previous != null) {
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
            selected.set(items.getFirst());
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
        Label badge = badges.get(item);
        if (badge == null) {
            return;
        }
        boolean shown = text != null && !text.isBlank();
        badge.setText(shown ? text : "");
        badge.setVisible(shown);
        badge.setManaged(shown);
    }
}
