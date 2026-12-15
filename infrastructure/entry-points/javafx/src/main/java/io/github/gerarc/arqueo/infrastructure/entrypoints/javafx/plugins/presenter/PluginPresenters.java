package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.presenter;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.ArqueoComposition;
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
 */
public record PluginPresenters(ListPluginsPresenter list, SetPluginApprovalPresenter approval,
        RescanPluginsPresenter rescan, UndoPluginChangesPresenter undo, ImportPluginFilePresenter importFile,
        Supplier<List<io.github.gerarc.arqueo.domain.importing.model.ImporterInfo>> importers,
        Supplier<List<io.github.gerarc.arqueo.pluginapi.domain.export.model.ExporterContribution>> exporters, java.util.function.Consumer<java.util.function.Consumer<io.github.gerarc.arqueo.domain.plugin.model.PluginNotice>> onNotice,
        Optional<Path> directory, Supplier<List<ViewContribution>> views,
        Consumer<Runnable> onChange, Consumer<String> viewOpened) {

    public static PluginPresenters create(ArqueoComposition composition, Executor background, Executor ui) {
        return new PluginPresenters(
                new ListPluginsPresenter(composition.listPlugins(), background, ui),
                new SetPluginApprovalPresenter(composition.setPluginApproval(), background, ui),
                new RescanPluginsPresenter(composition.rescanPlugins(), background, ui),
                new UndoPluginChangesPresenter(composition.undoActorChanges(), background, ui),
                new ImportPluginFilePresenter(composition.importFile(), background, ui),
                composition::pluginImporters, composition::pluginExporters,
                composition::onPluginNotice, composition.pluginDirectory(), composition::pluginViews, composition::addPluginListener,
                composition.notifyViewOpened()::notifyViewOpened);
    }
}
