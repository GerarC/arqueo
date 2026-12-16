package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.presenter;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.presenter.PanelPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UserPluginServices;
import io.github.gerarc.arqueo.pluginapi.infrastructure.entrypoints.javafx.view.model.ViewContribution;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * The presenters of the plugins card, with the folder the plugins are read from.
 *
 * @param list      lists the plugins
 * @param approval  approves (and starts) or revokes (and stops) one
 * @param rescan    looks at the plugins folder again
 * @param importFile imports a file with a plugin's importer
 * @param importers  the importers of the running plugins
 * @param exporters  the export formats of the running plugins
 * @param undo      reverts everything one plugin changed
 * @param onNotice  registers where the notices plugins ask to show go (on any thread)
 * @param directory the plugins folder; empty when external plugins are off
 * @param views     the views the running plugins contribute now
 * @param onChange  registers what runs after plugins started or stopped (on any thread)
 * @param viewOpened tells the plugins that listen which view the user opened
 * @param changes   lists what one plugin changed
 * @param pending   lists and answers the batches of writes that wait for the user
 * @param onPendingChange registers what runs when a batch starts or stops waiting (on any thread)
 * @param bulkThreshold how many rows a plugin may change at once without asking
 * @param saveBulkThreshold stores that number
 * @param settingsSections the settings sections the running plugins contribute
 * @param statusItems the status items the running plugins contribute
 * @param panel what "My panel" needs
 */
public record PluginPresenters(ListPluginsPresenter list, SetPluginApprovalPresenter approval,
        RescanPluginsPresenter rescan, UndoPluginChangesPresenter undo, ImportPluginFilePresenter importFile,
        Supplier<List<io.github.gerarc.arqueo.domain.importing.model.ImporterInfo>> importers,
        Supplier<List<io.github.gerarc.arqueo.pluginapi.domain.export.model.ExporterContribution>> exporters, java.util.function.Consumer<java.util.function.Consumer<io.github.gerarc.arqueo.domain.plugin.model.PluginNotice>> onNotice,
        Optional<Path> directory, Supplier<List<ViewContribution>> views,
        Consumer<Runnable> onChange, Consumer<String> viewOpened, ListPluginChangesPresenter changes,
        PendingPluginWritesPresenter pending, Consumer<Runnable> onPendingChange,
        java.util.function.IntSupplier bulkThreshold, java.util.function.IntConsumer saveBulkThreshold,
        Supplier<List<io.github.gerarc.arqueo.pluginapi.domain.settings.model.BoundSettings>> settingsSections,
        Supplier<List<io.github.gerarc.arqueo.pluginapi.domain.status.model.BoundStatusItem>> statusItems,
        io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.presenter.PanelPresenter panel) {

    public static PluginPresenters create(UserPluginServices composition, Executor background, Executor writer,
            Executor ui) {
        return new PluginPresenters(
                new ListPluginsPresenter(composition.listPlugins(), background, ui),
                new SetPluginApprovalPresenter(composition.setPluginApproval(), writer, ui),
                new RescanPluginsPresenter(composition.rescanPlugins(), writer, ui),
                new UndoPluginChangesPresenter(composition.undoActorChanges(), writer, ui),
                new ImportPluginFilePresenter(composition.importFile(), writer, ui),
                composition::pluginImporters, composition::pluginExporters,
                composition::onPluginNotice, composition.pluginDirectory(), composition::pluginViews, composition::addPluginListener,
                composition.notifyViewOpened()::notifyViewOpened,
                new ListPluginChangesPresenter(composition.listChanges(), background, ui),
                new PendingPluginWritesPresenter(composition.listPendingWrites(), composition.confirmPendingWrite(),
                        writer, ui),
                composition::onPendingWritesChange, composition.bulkWritePreference()::threshold,
                composition.bulkWritePreference()::save, composition::pluginSettingsSections,
                composition::pluginStatusItems,
                new io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.presenter.PanelPresenter(composition::pluginWidgets, composition.panelData(),
                        composition::panelCurrency));
    }
}
