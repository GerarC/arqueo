package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.parser.adapter;

import java.util.Optional;
import io.github.gerarc.arqueo.domain.statement.model.ParserFormat;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.DocumentText;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedStatement;
import io.github.gerarc.arqueo.pluginapi.domain.parser.exception.StatementFormatException;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.parser.mapper.DocumentTextMapper;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.parser.mapper.ParsedStatementMapper;

import java.util.List;
import java.util.Map;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.PARSE_PLUGIN_FAILURE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.PARSE_PLUGIN_FORMAT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.PARSE_PLUGIN_NO_STATEMENTS;

/**
 * Lets the application use a parser a plugin contributed. The plugin sees only the contract model; what it returns is
 * translated here and checked for reconciliation, so a plugin cannot make a statement count as reconciled.
 */
public final class PluginStatementParser implements StatementParser {

    private final io.github.gerarc.arqueo.pluginapi.domain.parser.spi.StatementParser plugin;

    private final Optional<ParserFormat> format;

    public PluginStatementParser(io.github.gerarc.arqueo.pluginapi.domain.parser.spi.StatementParser plugin) {
        this.plugin = plugin;
        this.format = read(plugin);
    }

    /** Asked once: screens read it often and it must not run plugin code each time. */
    private static Optional<ParserFormat> read(io.github.gerarc.arqueo.pluginapi.domain.parser.spi.StatementParser plugin) {
        try {
            return plugin.format().map(ParsedStatementMapper::toDomain);
        } catch (RuntimeException | LinkageError _) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<ParserFormat> format() {
        return format;
    }

    @Override
    public String id() {
        return plugin.id();
    }

    /** A plugin that throws while it looks at a document simply does not claim it. */
    @Override
    public boolean supports(ExtractedDocument document) {
        try {
            return plugin.supports(DocumentTextMapper.toContract(document));
        } catch (RuntimeException _) {
            return false;
        }
    }

    @Override
    public List<Statement> parse(ExtractedDocument document) {
        DocumentText text = DocumentTextMapper.toContract(document);
        List<ParsedStatement> parsed;
        try {
            parsed = plugin.parse(text);
        } catch (StatementFormatException e) {
            throw new StatementParseException(PARSE_PLUGIN_FORMAT, e.page(), e.line(),
                    Map.of("parser", id(), "reason", e.reason()));
        } catch (RuntimeException e) {
            throw new StatementParseException(PARSE_PLUGIN_FAILURE, 0, 0, Map.of("parser", id()));
        }
        if (parsed == null || parsed.isEmpty()) {
            throw new StatementParseException(PARSE_PLUGIN_NO_STATEMENTS, 0, 0, Map.of("parser", id()));
        }
        return parsed.stream().<Statement>map(statement -> ParsedStatementMapper.toDomain(statement,
                document.sha256())).toList();
    }
}
