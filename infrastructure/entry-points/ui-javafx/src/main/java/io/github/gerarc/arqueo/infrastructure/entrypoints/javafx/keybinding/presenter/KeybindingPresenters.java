package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.presenter;

import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingAction;
import io.github.gerarc.arqueo.domain.keybinding.model.Shortcut;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model.ViewMode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.ArqueoComposition;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.Executor;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_LEFT_PANEL;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_PALETTE;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_PRIVACY;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_RIGHT_PANEL;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.VIEW_ACTION_PREFIX;

/**
 * The presenters of the shortcuts, and the registration of the window's own actions (once, when the presenters are
 * built, so a language change that rebuilds the window does not register them again).
 *
 * @param list    lists the actions with their shortcuts
 * @param changes changes or resets them
 */
public record KeybindingPresenters(ListKeybindingsPresenter list, ChangeKeybindingsPresenter changes) {

    public static KeybindingPresenters create(ArqueoComposition composition, Executor background, Executor ui) {
        builtInActions().forEach(composition.keybindingRegistry()::register);
        return new KeybindingPresenters(
                new ListKeybindingsPresenter(composition.listKeybindings(), background, ui),
                new ChangeKeybindingsPresenter(composition.setKeybinding(), composition.resetKeybindings(),
                        background, ui));
    }

    /** The actions of the window with their default shortcuts; Ctrl+1 to Ctrl+9 and Ctrl+0 pick the first ten views. */
    static List<KeybindingAction> builtInActions() {
        List<KeybindingAction> actions = new ArrayList<>(List.of(
                action(ACTION_PALETTE, "ctrl+KeyK"), action(ACTION_LEFT_PANEL, "ctrl+KeyB"),
                action(ACTION_RIGHT_PANEL, "ctrl+shift+KeyB"), action(ACTION_PRIVACY, "ctrl+shift+KeyP")));
        ViewMode[] views = ViewMode.values();
        for (int index = 0; index < views.length; index++) {
            actions.add(action(VIEW_ACTION_PREFIX + views[index].name().toLowerCase(Locale.ROOT),
                    index < 10 ? "ctrl+Digit" + (index + 1) % 10 : null));
        }
        return actions;
    }

    private static KeybindingAction action(String id, String shortcut) {
        return new KeybindingAction(id, Optional.empty(), Optional.ofNullable(shortcut).map(Shortcut::parse));
    }
}
