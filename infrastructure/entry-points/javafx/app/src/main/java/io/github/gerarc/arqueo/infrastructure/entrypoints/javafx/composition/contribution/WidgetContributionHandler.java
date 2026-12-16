package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.model.ContributionHandler;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.BoundWidget;

import java.util.List;
import java.util.Set;

/**
 * Keeps the widgets plugins contribute, so "My panel" can offer them; a widget needs no UI code from the plugin.
 */
public final class WidgetContributionHandler implements ContributionHandler {

    private volatile List<BoundWidget> widgets = List.of();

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
        widgets = contributions.stream().map(BoundWidget.class::cast).toList();
    }

    /** The widgets of the running plugins; "My panel" shows the ones the user chose. */
    public List<BoundWidget> widgets() {
        return widgets;
    }
}
