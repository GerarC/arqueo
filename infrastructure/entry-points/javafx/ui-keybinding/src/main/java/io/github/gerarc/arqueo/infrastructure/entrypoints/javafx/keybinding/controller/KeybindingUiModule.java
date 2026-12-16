package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.controller;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.presenter.ChangeKeybindingsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.presenter.KeybindingPresenters;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.presenter.ListKeybindingsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiSettingsPage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UserPluginServices;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.beans.value.ObservableValue;
import javafx.scene.Parent;
import javafx.scene.layout.Region;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingUiModuleConstants.SETTINGS_ORDER;

/** The keyboard shortcuts of one window: binds them to the scene and offers their editor as a tab of Settings. */
public final class KeybindingUiModule implements UiModule {

    private final UiContext ui;
    private final KeybindingPresenters presenters;
    private final ShortcutBinder shortcuts;
    private final KeybindingsController editor;

    public KeybindingUiModule(UiContext ui) {
        this.ui = ui;
        UserPluginServices services = ui.host().service(UserPluginServices.class);
        this.presenters = new KeybindingPresenters(
                new ListKeybindingsPresenter(services.listKeybindings(), ui.background(), ui.ui()),
                new ChangeKeybindingsPresenter(services.setKeybinding(), services.resetKeybindings(), ui.background(),
                        ui.ui()),
                services.pluginActionHandlers());
        this.shortcuts = new ShortcutBinder(this::handlers, presenters.list());
        this.editor = new KeybindingsController(ui.messages(), presenters, shortcuts::reload);
    }

    /** What each action does now: the window and the modules' actions, plus those the user plugins contribute. */
    private Map<String, Runnable> handlers() {
        Map<String, Runnable> handlers = new HashMap<>(ui.host().actions());
        presenters.pluginHandlers().forEach((id, handler) -> handlers.put(id, () -> {
            try {
                handler.run();
            } catch (RuntimeException | LinkageError _) {
                ui.host().toast(ui.messages().get("plugin.action.failed", id), Tone.WARNING);
            }
        }));
        return handlers;
    }

    @Override
    public List<UiSettingsPage> settingsPages() {
        return List.of(new UiSettingsPage(SETTINGS_ORDER, ui.messages().get("settings.tab.shortcuts"),
                ui.messages().get("settings.shortcuts.title"), editor::root));
    }

    @Override
    public void attach(Parent windowRoot) {
        if (windowRoot instanceof Region region) {
            shortcuts.attach(region);
        }
    }

    @Override
    public Optional<ObservableValue<String>> paletteHint() {
        return Optional.of(shortcuts.paletteHint());
    }

    @Override
    public void pluginsChanged() {
        shortcuts.reload();
    }
}
