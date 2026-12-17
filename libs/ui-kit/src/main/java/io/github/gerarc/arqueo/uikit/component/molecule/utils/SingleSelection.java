package io.github.gerarc.arqueo.uikit.component.molecule.utils;

import javafx.beans.property.ObjectProperty;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;

import java.util.Objects;

/**
 * Keeps a group of toggle buttons and a "selected item" property in step: choosing a button sets the property,
 * setting the property chooses the button, and the group is never left empty unless {@link #clear()} asks for it.
 * Shared by the navigation menu and the segmented toggle.
 */
public final class SingleSelection<T> {

    private final ToggleGroup group = new ToggleGroup();
    private boolean clearing;

    public SingleSelection(ObjectProperty<T> selected) {
        group.selectedToggleProperty().addListener((observable, previous, current) -> {
            if (current == null) {
                // Never leave the control without a selection (unless asked): put the previous one back, if still listed.
                if (previous != null && !clearing && group.getToggles().contains(previous)) {
                    group.selectToggle(previous);
                }
                return;
            }
            selected.set(item(current));
        });
        selected.addListener((observable, previous, current) -> group.getToggles().stream()
                .filter(toggle -> Objects.equals(toggle.getUserData(), current))
                .findFirst()
                .ifPresent(group::selectToggle));
    }

    /** Puts the button in the group; it stands for the item. */
    public void add(ToggleButton button, T item) {
        button.setUserData(item);
        button.setToggleGroup(group);
    }

    /** Takes the button out of the group (the caller chooses another item when this one was selected). */
    public void remove(ToggleButton button) {
        button.setToggleGroup(null);
    }

    /** Shows no button as chosen. */
    public void clear() {
        clearing = true;
        try {
            group.selectToggle(null);
        } finally {
            clearing = false;
        }
    }

    /** The item of the first button of the group, or null when it is empty. */
    public T first() {
        return group.getToggles().isEmpty() ? null : item(group.getToggles().getFirst());
    }

    @SuppressWarnings("unchecked")
    private T item(Toggle toggle) {
        return (T) toggle.getUserData();
    }
}
