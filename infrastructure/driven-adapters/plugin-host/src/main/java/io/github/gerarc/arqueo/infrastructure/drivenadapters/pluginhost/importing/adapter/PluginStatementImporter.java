package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.importing.adapter;

import io.github.gerarc.arqueo.domain.importing.spi.StatementImporter;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.parser.mapper.ParsedStatementMapper;
import io.github.gerarc.arqueo.pluginapi.domain.importing.model.ImporterContribution;
import io.github.gerarc.arqueo.pluginapi.domain.parser.exception.StatementFormatException;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedStatement;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.PARSE_PLUGIN_FAILURE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.PARSE_PLUGIN_FORMAT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.PARSE_PLUGIN_NO_STATEMENTS;

/**
 * Lets the application use an importer a plugin contributed. The plugin returns what it read in the contract model;
 * the mapper checks that every statement reconciles, so a plugin cannot make a statement count as reconciled.
 */
public final class PluginStatementImporter implements StatementImporter {

    private final ImporterContribution contribution;

    public PluginStatementImporter(ImporterContribution contribution) {
        this.contribution = Objects.requireNonNull(contribution, "contribution");
    }

    @Override
    public String id() {
        return contribution.id();
    }

    @Override
    public String label() {
        return contribution.label();
    }

    @Override
    public String extension() {
        return contribution.extension();
    }

    @Override
    public List<Statement> read(byte[] content, String sha256) {
        List<ParsedStatement> parsed;
        try {
            parsed = contribution.importer().read(content.clone());
        } catch (StatementFormatException e) {
            throw new StatementParseException(PARSE_PLUGIN_FORMAT, e.page(), e.line(),
                    Map.of("parser", id(), "reason", e.reason()));
        } catch (RuntimeException e) {
            throw new StatementParseException(PARSE_PLUGIN_FAILURE, 0, 0, Map.of("parser", id()));
        }
        if (parsed == null || parsed.isEmpty()) {
            throw new StatementParseException(PARSE_PLUGIN_NO_STATEMENTS, 0, 0, Map.of("parser", id()));
        }
        return parsed.stream().<Statement>map(statement -> ParsedStatementMapper.toDomain(statement, sha256)).toList();
    }
}
