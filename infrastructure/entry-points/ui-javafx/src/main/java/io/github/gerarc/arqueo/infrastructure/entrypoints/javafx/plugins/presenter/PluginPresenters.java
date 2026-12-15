package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.presenter;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.ArqueoComposition;

import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.Executor;

/**
 * The presenters of the plugins card, with the folder the plugins are read from.
 *
 * @param list      lists the plugins
 * @param approval  approves or revokes one
 * @param directory the plugins folder; empty when external plugins are off
 */
public record PluginPresenters(ListPluginsPresenter list, SetPluginApprovalPresenter approval,
        Optional<Path> directory) {

    public static PluginPresenters create(ArqueoComposition composition, Executor background, Executor ui) {
        return new PluginPresenters(
                new ListPluginsPresenter(composition.listPlugins(), background, ui),
                new SetPluginApprovalPresenter(composition.setPluginApproval(), background, ui),
                composition.pluginDirectory());
    }
}
