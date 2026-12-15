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
 * @param undo      reverts everything one plugin changed
 * @param directory the plugins folder; empty when external plugins are off
 * @param views     the views the running plugins contribute now
 * @param onChange  registers what runs after plugins started or stopped (on any thread)
 */
public record PluginPresenters(ListPluginsPresenter list, SetPluginApprovalPresenter approval,
        RescanPluginsPresenter rescan, UndoPluginChangesPresenter undo, Optional<Path> directory, Supplier<List<ViewContribution>> views,
        Consumer<Runnable> onChange) {

    public static PluginPresenters create(ArqueoComposition composition, Executor background, Executor ui) {
        return new PluginPresenters(
                new ListPluginsPresenter(composition.listPlugins(), background, ui),
                new SetPluginApprovalPresenter(composition.setPluginApproval(), background, ui),
                new RescanPluginsPresenter(composition.rescanPlugins(), background, ui),
                new UndoPluginChangesPresenter(composition.undoActorChanges(), background, ui),
                composition.pluginDirectory(), composition::pluginViews, composition::addPluginListener);
    }
}
