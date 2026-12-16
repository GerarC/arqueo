package io.github.gerarc.arqueo.application.statement.plugin;

import io.github.gerarc.arqueo.application.statement.utils.LiveStatementParserCatalog;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParserCatalog;
import io.github.gerarc.arqueo.kernelapi.plugin.api.PluginContext;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;
import io.github.gerarc.arqueo.kernelapi.plugin.spi.Plugin;

import static io.github.gerarc.arqueo.domain.statement.utils.constants.StatementExtensionPoints.PARSER;

/**
 * System plugin "statements": owns the statement parser extension point. Parser plugins contribute to it; the import
 * asks the catalog this plugin provides, so every parser, bundled or from a user, goes through the same reconciliation.
 */
public final class StatementsPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("statements", "1", "Statements");
    }

    @Override
    public void start(PluginContext context) {
        LiveStatementParserCatalog catalog = new LiveStatementParserCatalog();
        context.onContributions(PARSER, catalog);
        context.provide(StatementParserCatalog.class, catalog);
    }
}
