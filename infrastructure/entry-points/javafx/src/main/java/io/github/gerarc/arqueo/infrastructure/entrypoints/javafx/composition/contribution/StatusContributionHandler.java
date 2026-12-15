package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.model.ContributionHandler;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants;
import io.github.gerarc.arqueo.pluginapi.domain.status.model.BoundStatusItem;

import java.util.List;
import java.util.Set;

/** Keeps the status items the running plugins contribute, for the window to show. */
public final class StatusContributionHandler implements ContributionHandler {

    private volatile List<BoundStatusItem> items = List.of();

    @Override
    public String kind() {
        return PluginApiConstants.KIND_STATUS;
    }

    @Override
    public Set<String> reservedIds() {
        return Set.of();
    }

    @Override
    public void apply(List<Contribution> contributions) {
        items = contributions.stream().map(BoundStatusItem.class::cast).toList();
    }

    public List<BoundStatusItem> items() {
        return items;
    }
}
