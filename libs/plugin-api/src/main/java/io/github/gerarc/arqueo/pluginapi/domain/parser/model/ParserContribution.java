package io.github.gerarc.arqueo.pluginapi.domain.parser.model;

import io.github.gerarc.arqueo.pluginapi.domain.parser.spi.StatementParser;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;

import java.util.Objects;

import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.KIND_PARSER;

/**
 * Adds a statement parser. The id of the contribution is the id of the parser.
 *
 * @param parser the parser strategy
 */
public record ParserContribution(StatementParser parser) implements Contribution {

    public ParserContribution {
        Objects.requireNonNull(parser, "parser");
    }

    @Override
    public String kind() {
        return KIND_PARSER;
    }

    @Override
    public String id() {
        return parser.id();
    }
}
