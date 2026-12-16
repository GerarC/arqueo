package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.model.ContributionHandler;
import io.github.gerarc.arqueo.domain.importing.spi.StatementImporter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.importing.adapter.PluginStatementImporter;
import io.github.gerarc.arqueo.pluginapi.domain.importing.model.ImporterContribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants;

import java.util.List;
import java.util.Set;

/** Keeps the importers of the running plugins; the import of a file reads them live. */
public final class ImporterContributionHandler implements ContributionHandler {

    private volatile List<StatementImporter> importers = List.of();

    @Override
    public String kind() {
        return PluginApiConstants.KIND_IMPORTER;
    }

    @Override
    public Set<String> reservedIds() {
        return Set.of();
    }

    @Override
    public void apply(List<Contribution> contributions) {
        importers = contributions.stream()
                .<StatementImporter>map(contribution -> new PluginStatementImporter((ImporterContribution) contribution))
                .toList();
    }

    public List<StatementImporter> importers() {
        return importers;
    }
}
