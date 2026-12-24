package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.plugin;

import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.parser.NuAccountParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.parser.NuCardParser;

import static io.github.gerarc.arqueo.domain.statement.utils.constants.StatementExtensionPoints.PARSER;

/** System plugin "parsers-nu": the Nu account (current and legacy layout) and card parsers. */
public final class NuParsersPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("parsers-nu", "1", "Nu parsers");
    }

    @Override
    public void configure(Registry registry) {
        registry.contribute(PARSER, new NuAccountParser());
        registry.contribute(PARSER, NuAccountParser.legacy());
        registry.contribute(PARSER, new NuCardParser());
    }
}
