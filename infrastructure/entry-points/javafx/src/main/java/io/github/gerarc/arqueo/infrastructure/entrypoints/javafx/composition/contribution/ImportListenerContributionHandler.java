package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.importing.adapter.ImportEventAdapter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.model.ContributionHandler;
import io.github.gerarc.arqueo.pluginapi.domain.importing.model.ImportListenerContribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants;

import java.util.List;
import java.util.Set;

/** Hands the import listeners plugins contribute to the adapter the import use case tells. */
public final class ImportListenerContributionHandler implements ContributionHandler {

    private final ImportEventAdapter events;

    public ImportListenerContributionHandler(ImportEventAdapter events) {
        this.events = events;
    }

    @Override
    public String kind() {
        return PluginApiConstants.KIND_IMPORT_LISTENER;
    }

    @Override
    public Set<String> reservedIds() {
        return Set.of();
    }

    @Override
    public void apply(List<Contribution> contributions) {
        events.listen(contributions.stream()
                .map(contribution -> ((ImportListenerContribution) contribution).listener()).toList());
    }
}
