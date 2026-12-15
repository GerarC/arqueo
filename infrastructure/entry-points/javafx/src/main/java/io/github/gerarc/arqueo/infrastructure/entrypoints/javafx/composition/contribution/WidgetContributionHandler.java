package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.model.ContributionHandler;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.WidgetRenderer;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.BoundWidget;
import io.github.gerarc.arqueo.pluginapi.infrastructure.entrypoints.javafx.view.model.ViewContribution;

import java.util.List;
import java.util.Set;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.constants.WidgetConstants.VIEW_ID_PREFIX;

/**
 * Keeps the widgets plugins contribute and offers each one to the window as a view of its own (its title in the views
 * menu, the rendered widget as content), so a widget needs no UI code from the plugin.
 */
public final class WidgetContributionHandler implements ContributionHandler {

    private volatile List<ViewContribution> views = List.of();

    @Override
    public String kind() {
        return PluginApiConstants.KIND_WIDGET;
    }

    @Override
    public Set<String> reservedIds() {
        return Set.of();
    }

    @Override
    public void apply(List<Contribution> contributions) {
        views = contributions.stream().map(BoundWidget.class::cast)
                .map(bound -> new ViewContribution(VIEW_ID_PREFIX + bound.id(), bound.widget().title(),
                        () -> WidgetRenderer.render(bound)))
                .toList();
    }

    /** The widgets of the running plugins, as views. */
    public List<ViewContribution> views() {
        return views;
    }
}
