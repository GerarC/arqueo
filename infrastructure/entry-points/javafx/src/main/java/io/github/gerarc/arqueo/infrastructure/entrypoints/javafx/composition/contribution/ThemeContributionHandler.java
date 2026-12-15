package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.model.ContributionHandler;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants;
import io.github.gerarc.arqueo.pluginapi.domain.theme.model.ThemeContribution;
import io.github.gerarc.arqueo.uikit.theme.ThemeManager;
import io.github.gerarc.arqueo.uikit.theme.ThemeVariant;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Keeps the themes plugins contribute; the window hands them to the theme manager on the JavaFX thread. */
public final class ThemeContributionHandler implements ContributionHandler {

    private volatile List<ThemeContribution> themes = List.of();

    @Override
    public String kind() {
        return PluginApiConstants.KIND_THEME;
    }

    @Override
    public Set<String> reservedIds() {
        return ThemeManager.instance().available().stream().map(ThemeVariant::id).collect(Collectors.toSet());
    }

    @Override
    public void apply(List<Contribution> contributions) {
        themes = contributions.stream().map(ThemeContribution.class::cast).toList();
    }

    /** The themes of the running plugins. */
    public List<ThemeContribution> themes() {
        return themes;
    }
}
