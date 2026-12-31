package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.settings.controller;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiSettingsPage;
import io.github.gerarc.arqueo.domain.data.api.GetLastBackupServicePort;
import io.github.gerarc.arqueo.domain.data.api.RestoreBackupServicePort;
import io.github.gerarc.arqueo.domain.data.api.ExportBackupServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiMenuEntry;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiActionIds;
import javafx.stage.Stage;

import java.util.List;
import java.util.Map;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.settings.utils.constants.SettingsUiModuleConstants.DATA_TAB_ORDER;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.settings.utils.constants.SettingsUiModuleConstants.TOOLS_ORDER;

/**
 * The Settings window. It is built when it opens, so it lists the cards and tabs every other module of the window
 * adds to it, whenever those were created.
 */
public final class SettingsUiModule implements UiModule {

    private final UiContext ui;
    private SettingsController settings;

    private final BackupPage backup;

    public SettingsUiModule(ExportBackupServicePort export, RestoreBackupServicePort restore,
            GetLastBackupServicePort lastBackup, UiContext ui) {
        this.ui = ui;
        this.backup = new BackupPage(ui, export, restore, lastBackup);
    }

    @Override
    public List<UiSettingsPage> settingsPages() {
        return List.of(new UiSettingsPage(DATA_TAB_ORDER, ui.messages().get("settings.tab.data"),
                ui.messages().get("settings.backup.title"), backup::content));
    }

    @Override
    public List<UiMenuEntry> toolsMenu() {
        return List.of(new UiMenuEntry(TOOLS_ORDER, ui.messages().get("settings.action.open"), this::open));
    }

    @Override
    public Map<String, Runnable> actions() {
        return Map.of(UiActionIds.SETTINGS, this::open);
    }

    /** Opens the window, or brings it to the front. */
    public void open() {
        window().open();
    }

    /** The window of Settings, for developer screenshots. */
    public Stage stage() {
        return window().window().stage();
    }

    private SettingsController window() {
        if (settings == null) {
            settings = new SettingsController(ui.messages(), ui.labels(), ui.host().language(),
                    ui.host()::chooseLanguage, ui.host().settingsSections(), ui.host().settingsPages(),
                    ui.host()::owner);
        }
        return settings;
    }
}
