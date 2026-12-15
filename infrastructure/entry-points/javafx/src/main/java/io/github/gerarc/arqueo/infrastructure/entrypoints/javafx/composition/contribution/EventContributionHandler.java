package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.event.adapter.EventBusAdapter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.model.ContributionHandler;
import io.github.gerarc.arqueo.pluginapi.domain.event.model.EventSubscription;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants;

import java.util.List;
import java.util.Set;

/** Hands the event subscriptions plugins contribute to the event bus the use cases publish to. */
public final class EventContributionHandler implements ContributionHandler {

    private final EventBusAdapter bus;

    public EventContributionHandler(EventBusAdapter bus) {
        this.bus = bus;
    }

    @Override
    public String kind() {
        return PluginApiConstants.KIND_EVENT;
    }

    @Override
    public Set<String> reservedIds() {
        return Set.of();
    }

    @Override
    public void apply(List<Contribution> contributions) {
        bus.subscribe(contributions.stream().<EventSubscription<?>>map(EventSubscription.class::cast).toList());
    }
}
