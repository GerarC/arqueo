package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.model.ContributionHandler;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants;
import io.github.gerarc.arqueo.pluginapi.domain.settings.model.BoundSettings;

import java.util.List;
import java.util.Set;

/** Keeps the settings sections the running plugins contribute, for the Settings window to draw. */
public final class SettingsContributionHandler implements ContributionHandler {

    private volatile List<BoundSettings> sections = List.of();

    @Override
    public String kind() {
        return PluginApiConstants.KIND_SETTINGS;
    }

    @Override
    public Set<String> reservedIds() {
        return Set.of();
    }

    @Override
    public void apply(List<Contribution> contributions) {
        sections = contributions.stream().map(BoundSettings.class::cast).toList();
    }

    public List<BoundSettings> sections() {
        return sections;
    }
}
