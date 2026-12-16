package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.plugin;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.parser.NuAccountParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.parser.NuCardParser;
import io.github.gerarc.arqueo.kernelapi.plugin.api.PluginContext;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;
import io.github.gerarc.arqueo.kernelapi.plugin.spi.Plugin;

import static io.github.gerarc.arqueo.domain.statement.utils.constants.StatementExtensionPoints.PARSER;

/** System plugin "parsers-nu": the Nu account (current and legacy layout) and card parsers. */
public final class NuParsersPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("parsers-nu", "1", "Nu parsers").requiring("statements");
    }

    @Override
    public void start(PluginContext context) {
        context.contribute(PARSER, new NuAccountParser());
        context.contribute(PARSER, NuAccountParser.legacy());
        context.contribute(PARSER, new NuCardParser());
    }
}
