package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.controller;

import io.github.gerarc.arqueo.domain.importing.model.AlreadyImported;
import io.github.gerarc.arqueo.domain.importing.model.Failed;
import io.github.gerarc.arqueo.domain.importing.model.Imported;
import io.github.gerarc.arqueo.domain.importing.model.ImporterInfo;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.PanelPreference;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.controller.PanelController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.utils.constants.PanelConstants;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.presenter.PluginPresenters;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiScope;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiSettingsPage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiSettingsSection;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiTopBarItem;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UserPluginServices;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.PluginViewHost;
import io.github.gerarc.arqueo.pluginapi.infrastructure.entrypoints.javafx.view.model.ViewContribution;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.uikit.component.organism.model.Command;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.application.Platform;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants.PluginsUiModuleConstants.PANEL_CARD_GAP;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants.PluginsUiModuleConstants.PLUGINS_TAB_ORDER;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants.PluginsUiModuleConstants.PANEL_CARD_ORDER;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants.PluginsUiModuleConstants.STATUS_ORDER;

/**
 * Everything of the user-plugin runtime that a window shows: the views the plugins contribute and "My panel", the
 * status items beside the health pill, the notices as toasts, the plugin manager in Settings and the importers in the
 * palette.
 */
public final class PluginsUiModule implements UiModule {

    private final UiContext ui;
    private final PluginPresenters plugins;
    private final PluginsController manager;
    private final PluginStatusItems status = new PluginStatusItems();
    private final PanelPreference panelPreference = new PanelPreference();
    private final PanelController panelView;
    private final ViewContribution panelContribution;
    /** One host per view contribution, kept while the plugin runs so its view keeps its state. */
    private final Map<ViewContribution, PluginViewHost> hosts = new LinkedHashMap<>();

    public PluginsUiModule(UiContext ui) {
        this.ui = ui;
        this.plugins = PluginPresenters.create(ui.host().service(UserPluginServices.class), ui.background(), ui.writer(), ui.ui());
        this.manager = new PluginsController(ui.messages(), plugins, ui.host()::owner);
        this.panelView = new PanelController(ui.messages(), plugins.panel(), panelPreference, ui.host()::owner);
        this.panelContribution = new ViewContribution(PanelConstants.VIEW_ID, ui.messages().get("panel.title"),
                panelView::root);
        refreshHosts();
        plugins.onNotice().accept(notice -> Platform.runLater(() -> ui.host().toast(
                ui.messages().get("plugins.notice", notice.pluginId(), notice.message()), switch (notice.level()) {
                    case "ERROR" -> Tone.DANGER;
                    case "WARNING" -> Tone.WARNING;
                    default -> Tone.NEUTRAL;
                })));
        plugins.onChange().accept(() -> Platform.runLater(ui.host()::pluginViewsChanged));
        status.show(plugins.statusItems().get());
    }

    /** "My panel" is listed with the plugin views, which are not loaded on their own: it listens to every scope. */
    @Override
    public boolean eager() {
        return true;
    }

    @Override
    public void load(UiScope scope) {
        panelView.showCurrency(scope.currency());
    }

    @Override
    public List<PluginViewHost> pluginViews() {
        return List.copyOf(hosts.values());
    }

    @Override
    public List<UiTopBarItem> topBar() {
        return List.of(new UiTopBarItem(STATUS_ORDER, status.root()));
    }

    @Override
    public List<UiSettingsPage> settingsPages() {
        return List.of(new UiSettingsPage(PLUGINS_TAB_ORDER, ui.messages().get("settings.tab.plugins"),
                ui.messages().get("settings.plugins.title"), manager::root));
    }

    @Override
    public List<UiSettingsSection> settingsSections() {
        return List.of(new UiSettingsSection(PANEL_CARD_ORDER, ui.messages().get("settings.panel.title"), () -> {
            CheckBox panel = new CheckBox(ui.messages().get("settings.panel.toggle"));
            panel.setSelected(panelPreference.enabled());
            panel.selectedProperty().addListener((observable, before, now) -> {
                panelPreference.setEnabled(now);
                ui.host().pluginViewsChanged();
            });
            Label note = new MutedLabel(ui.messages().get("settings.panel.note"), true);
            return new VBox(PANEL_CARD_GAP, panel, note);
        }));
    }

    @Override
    public List<Command> commands() {
        String group = ui.messages().get("palette.group.action");
        return plugins.importers().get().stream().map(importer -> new Command(group,
                ui.messages().get("plugins.import.command", importer.label()), () -> importWith(importer))).toList();
    }

    @Override
    public void viewShown(String viewId) {
        plugins.viewOpened().accept(viewId);
    }

    /** Plugins started or stopped: the views of the stopped ones leave, the new ones are listed. */
    @Override
    public void pluginsChanged() {
        status.show(plugins.statusItems().get());
        refreshHosts();
        if (panelPreference.enabled()) {
            panelView.refresh();
        }
    }

    private void refreshHosts() {
        List<ViewContribution> views = new ArrayList<>(plugins.views().get());
        if (panelPreference.enabled()) {
            views.add(panelContribution);
        }
        hosts.keySet().removeIf(view -> !views.contains(view));
        views.forEach(view -> hosts.computeIfAbsent(view, added -> new PluginViewHost(added, ui.messages())));
    }

    private void importWith(ImporterInfo importer) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(ui.messages().get("plugins.import.chooser", importer.label()));
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(importer.label(), "*." + importer.extension()));
        File chosen = chooser.showOpenDialog(ui.host().owner());
        if (chosen == null) {
            return;
        }
        CodeMessages codes = new CodeMessages(ui.messages());
        plugins.importFile().importFile(importer.id(), chosen.toPath(), result -> {
            switch (result) {
                case Imported imported -> {
                    ui.host().toast(ui.messages().get("plugins.import.done", imported.newMovements()), Tone.SUCCESS);
                    ui.host().importFinished();
                }
                case AlreadyImported ignored ->
                        ui.host().toast(ui.messages().get("plugins.import.already"), Tone.WARNING);
                case Failed failed -> ui.host().toast(ui.messages().get("plugins.import.failed",
                        codes.describe(failed.code(), failed.params())), Tone.DANGER);
                default -> ui.host().toast(ui.messages().get("plugins.import.failed",
                        result.getClass().getSimpleName()), Tone.DANGER);
            }
        }, error -> ui.host().toast(ui.messages().get("plugins.import.failed",
                codes.describe(error.code(), error.params())), Tone.DANGER));
    }
}
