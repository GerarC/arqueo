package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.presenter;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.ArqueoComposition;

import java.util.Map;

import java.util.concurrent.Executor;


/**
 * The presenters of the shortcuts.
 *
 * @param list    lists the actions with their shortcuts
 * @param changes        changes or resets them
 * @param pluginHandlers what the actions that plugins contribute do, by action id
 */
public record KeybindingPresenters(ListKeybindingsPresenter list, ChangeKeybindingsPresenter changes,
        Map<String, Runnable> pluginHandlers) {

    public static KeybindingPresenters create(ArqueoComposition composition, Executor background, Executor ui) {
        return new KeybindingPresenters(
                new ListKeybindingsPresenter(composition.listKeybindings(), background, ui),
                new ChangeKeybindingsPresenter(composition.setKeybinding(), composition.resetKeybindings(),
                        background, ui),
                composition.pluginActionHandlers());
    }
}
