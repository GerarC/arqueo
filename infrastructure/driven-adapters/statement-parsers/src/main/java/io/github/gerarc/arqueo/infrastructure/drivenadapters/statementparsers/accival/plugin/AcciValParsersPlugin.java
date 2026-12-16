package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.plugin;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.parser.AcciValUnifiedParser;
import io.github.gerarc.arqueo.kernelapi.plugin.api.PluginContext;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;
import io.github.gerarc.arqueo.kernelapi.plugin.spi.Plugin;

import static io.github.gerarc.arqueo.domain.statement.utils.constants.StatementExtensionPoints.PARSER;

/** System plugin "parsers-accival": the unified AcciVal statement parser. */
public final class AcciValParsersPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("parsers-accival", "1", "AcciVal parsers").requiring("statements");
    }

    @Override
    public void start(PluginContext context) {
        context.contribute(PARSER, new AcciValUnifiedParser());
    }
}
