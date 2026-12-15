package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.model.ContributionHandler;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.parser.adapter.PluginStatementParser;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParserContribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Puts the parsers plugins contribute after the built-in ones; the parser registry reads {@link #parsers} live. */
public final class ParserContributionHandler implements ContributionHandler {

    private final List<StatementParser> builtIn;
    private volatile List<StatementParser> fromPlugins = List.of();

    public ParserContributionHandler(List<StatementParser> builtIn) {
        this.builtIn = List.copyOf(builtIn);
    }

    @Override
    public String kind() {
        return PluginApiConstants.KIND_PARSER;
    }

    @Override
    public Set<String> reservedIds() {
        return builtIn.stream().map(StatementParser::id).collect(Collectors.toSet());
    }

    @Override
    public void apply(List<Contribution> contributions) {
        fromPlugins = contributions.stream()
                .map(contribution -> (StatementParser) new PluginStatementParser(
                        ((ParserContribution) contribution).parser()))
                .toList();
    }

    /** The built-in parsers, then the ones of the running plugins. */
    public List<StatementParser> parsers() {
        List<StatementParser> all = new ArrayList<>(builtIn);
        all.addAll(fromPlugins);
        return all;
    }
}
