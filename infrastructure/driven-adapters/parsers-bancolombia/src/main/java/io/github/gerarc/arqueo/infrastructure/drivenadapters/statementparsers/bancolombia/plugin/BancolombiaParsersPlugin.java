package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.plugin;

import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaCardParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaFundParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaLegacyCardParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaSavingsParser;

import static io.github.gerarc.arqueo.domain.statement.utils.constants.StatementExtensionPoints.PARSER;

/** System plugin "parsers-bancolombia": the savings, card, legacy card and fund statement parsers. */
public final class BancolombiaParsersPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("parsers-bancolombia", "1", "Bancolombia parsers");
    }

    @Override
    public void configure(Registry registry) {
        registry.contribute(PARSER, new BancolombiaSavingsParser());
        registry.contribute(PARSER, new BancolombiaCardParser());
        registry.contribute(PARSER, new BancolombiaLegacyCardParser());
        registry.contribute(PARSER, new BancolombiaFundParser());
    }
}
