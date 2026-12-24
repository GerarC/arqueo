package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.plugin;

import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.parser.AcciValUnifiedParser;

import static io.github.gerarc.arqueo.domain.statement.utils.constants.StatementExtensionPoints.PARSER;

/** System plugin "parsers-accival": the unified AcciVal statement parser. */
public final class AcciValParsersPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("parsers-accival", "1", "AcciVal parsers");
    }

    @Override
    public void configure(Registry registry) {
        registry.contribute(PARSER, new AcciValUnifiedParser());
    }
}
