package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.model.ContributionHandler;
import io.github.gerarc.arqueo.pluginapi.domain.export.model.ExporterContribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/** Keeps the export formats of the running plugins. {@code csv} and {@code xlsx} stay with Arqueo. */
public final class ExporterContributionHandler implements ContributionHandler {

    private static final Set<String> RESERVED_EXTENSIONS = Set.of("csv", "xlsx");

    private volatile List<ExporterContribution> exporters = List.of();

    @Override
    public String kind() {
        return PluginApiConstants.KIND_EXPORTER;
    }

    @Override
    public Set<String> reservedIds() {
        return RESERVED_EXTENSIONS;
    }

    @Override
    public void apply(List<Contribution> contributions) {
        exporters = contributions.stream().map(ExporterContribution.class::cast)
                .filter(exporter -> !RESERVED_EXTENSIONS.contains(exporter.extension())).toList();
    }

    public List<ExporterContribution> exporters() {
        return exporters;
    }

    /** The exporter of a file name, by its extension. */
    public Optional<ExporterContribution> forFile(String fileName) {
        String lower = fileName.toLowerCase(Locale.ROOT);
        return exporters.stream().filter(exporter -> lower.endsWith("." + exporter.extension())).findFirst();
    }
}
