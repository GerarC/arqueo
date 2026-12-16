package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.controller;

import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingEntry;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.presenter.ListKeybindingsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.ShortcutKeys;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.Scene;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.Region;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_PALETTE;

/**
 * Puts the shortcuts the user has now on the scene of the window: each action that has a handler and a shortcut gets an
 * accelerator. {@link #reload()} reads them again and replaces the accelerators this class installed (and no others).
 */
public final class ShortcutBinder {

    private final Supplier<Map<String, Runnable>> handlers;
    private final ListKeybindingsPresenter list;
    private final Set<KeyCombination> installed = new HashSet<>();
    private final StringProperty paletteHint = new SimpleStringProperty("");
    private Scene scene;

    /**
     * @param handlers what each action does now, by action id, asked again on every reload (plugins come and go); an
     *                 action without a handler is not bound
     */
    public ShortcutBinder(Supplier<Map<String, Runnable>> handlers, ListKeybindingsPresenter list) {
        this.handlers = handlers;
        this.list = list;
    }

    /** Installs the shortcuts on the scene of the node as soon as it has one. */
    public void attach(Region root) {
        root.sceneProperty().addListener((observable, previous, current) -> {
            scene = current;
            if (current != null) {
                reload();
            }
        });
        if (root.getScene() != null) {
            scene = root.getScene();
            reload();
        }
    }

    /** The shortcut of the command palette as the user reads it, for the hint of the search field. */
    public StringProperty paletteHint() {
        return paletteHint;
    }

    public void reload() {
        list.load(this::apply, error -> { });
    }

    private void apply(List<KeybindingEntry> entries) {
        if (scene == null) {
            return;
        }
        installed.forEach(scene.getAccelerators()::remove);
        installed.clear();
        paletteHint.set("");
        Map<String, Runnable> handlers = this.handlers.get();
        for (KeybindingEntry entry : entries) {
            String id = entry.action().id();
            if (id.equals(ACTION_PALETTE)) {
                paletteHint.set(entry.shortcut().map(ShortcutKeys::display).orElse(""));
            }
            Runnable handler = handlers.get(id);
            if (handler != null && entry.shortcut().isPresent()) {
                ShortcutKeys.toCombination(entry.shortcut().get()).ifPresent(combination -> {
                    scene.getAccelerators().put(combination, handler);
                    installed.add(combination);
                });
            }
        }
    }
}
