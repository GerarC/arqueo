package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils;

import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingAction;
import io.github.gerarc.arqueo.domain.keybinding.model.Shortcut;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.ViewMode;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_LEFT_PANEL;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_PALETTE;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_PRIVACY;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_RIGHT_PANEL;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_SETTINGS;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.VIEW_ACTION_PREFIX;

/** The actions of the window itself with their default shortcuts. */
public final class BuiltInActions {

    private BuiltInActions() {
    }

    /** The actions of the window; Ctrl+1 to Ctrl+9 pick the first nine views, Ctrl+, opens Settings. */
    public static List<KeybindingAction> all() {
        List<KeybindingAction> actions = new ArrayList<>(List.of(
                action(ACTION_PALETTE, "ctrl+KeyK"), action(ACTION_LEFT_PANEL, "ctrl+KeyB"),
                action(ACTION_RIGHT_PANEL, "ctrl+shift+KeyB"), action(ACTION_PRIVACY, "ctrl+shift+KeyP"),
                action(ACTION_SETTINGS, "ctrl+Comma")));
        List<ViewMode> views = ViewMode.builtIn();
        for (int index = 0; index < views.size(); index++) {
            actions.add(action(VIEW_ACTION_PREFIX + views.get(index).name().toLowerCase(Locale.ROOT),
                    index < 10 ? "ctrl+Digit" + (index + 1) % 10 : null));
        }
        return actions;
    }

    private static KeybindingAction action(String id, String shortcut) {
        return new KeybindingAction(id, Optional.empty(), Optional.ofNullable(shortcut).map(Shortcut::parse));
    }
}
