package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.plugin;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaCardParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaFundParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaLegacyCardParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaSavingsParser;
import io.github.gerarc.arqueo.kernelapi.plugin.api.PluginContext;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;
import io.github.gerarc.arqueo.kernelapi.plugin.spi.Plugin;

import static io.github.gerarc.arqueo.domain.statement.utils.constants.StatementExtensionPoints.PARSER;

/** System plugin "parsers-bancolombia": the savings, card, legacy card and fund statement parsers. */
public final class BancolombiaParsersPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("parsers-bancolombia", "1", "Bancolombia parsers").requiring("statements");
    }

    @Override
    public void start(PluginContext context) {
        context.contribute(PARSER, new BancolombiaSavingsParser());
        context.contribute(PARSER, new BancolombiaCardParser());
        context.contribute(PARSER, new BancolombiaLegacyCardParser());
        context.contribute(PARSER, new BancolombiaFundParser());
    }
}
