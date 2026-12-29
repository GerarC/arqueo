package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils;

import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingAction;
import io.github.gerarc.arqueo.domain.keybinding.model.Shortcut;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_LEFT_PANEL;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_PALETTE;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_PRIVACY;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_CLASSIFY;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_RIGHT_PANEL;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_SETTINGS;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.VIEW_ACTION_PREFIX;

/** The actions of the window itself with their default shortcuts. */
public final class BuiltInActions {

    private BuiltInActions() {
    }

    /** The actions of the window itself; Ctrl+, opens Settings. The views add their own (see {@link #viewAction}). */
    public static List<KeybindingAction> all() {
        List<KeybindingAction> actions = new ArrayList<>(List.of(
                action(ACTION_PALETTE, "ctrl+KeyK"), action(ACTION_LEFT_PANEL, "ctrl+KeyB"),
                action(ACTION_RIGHT_PANEL, "ctrl+shift+KeyB"), action(ACTION_PRIVACY, "ctrl+shift+KeyP"),
                action(ACTION_SETTINGS, "ctrl+Comma"), action(ACTION_CLASSIFY, "ctrl+shift+KeyC")));
        return actions;
    }

    /** The action that shows a view: Ctrl+1 to Ctrl+0 pick the first ten views of the menu. */
    public static KeybindingAction viewAction(String id, String title, int position) {
        return new KeybindingAction(id, Optional.of(title),
                Optional.ofNullable(position < 10 ? "ctrl+Digit" + (position + 1) % 10 : null).map(Shortcut::parse));
    }

    private static KeybindingAction action(String id, String shortcut) {
        return new KeybindingAction(id, Optional.empty(), Optional.ofNullable(shortcut).map(Shortcut::parse));
    }
}
