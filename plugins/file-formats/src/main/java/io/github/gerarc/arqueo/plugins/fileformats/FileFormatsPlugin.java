package io.github.gerarc.arqueo.plugins.fileformats;

import io.github.gerarc.arqueo.pluginapi.domain.export.model.ExporterContribution;
import io.github.gerarc.arqueo.pluginapi.domain.importing.model.ImporterContribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.api.PluginContext;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.spi.ArqueoPlugin;

/** Adds a Markdown table to the export dialog and lets Arqueo import statements from a simple CSV file. */
public final class FileFormatsPlugin implements ArqueoPlugin {

    @Override
    public void register(PluginContext context) {
        context.contribute(new ExporterContribution("formats.markdown", "Markdown table", "md",
                new MarkdownTableWriter()));
        context.contribute(new ImporterContribution("formats.csv", "Statement CSV", "csv", new CsvStatementImporter()));
    }
}
