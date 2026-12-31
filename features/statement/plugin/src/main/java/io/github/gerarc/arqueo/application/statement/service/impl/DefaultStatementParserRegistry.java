package io.github.gerarc.arqueo.application.statement.service.impl;

import java.util.Map;
import java.util.HashMap;
import io.github.gerarc.arqueo.domain.statement.model.ParserFormat;
import io.github.gerarc.arqueo.application.statement.service.StatementParserRegistry;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.statement.exception.AmbiguousStatementException;
import io.github.gerarc.arqueo.domain.statement.exception.UnsupportedStatementException;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Picks the parser strategy that recognizes a document. The strategies are handed in by the
 * composition root, so adding a format never changes this class. They can be a live list: plugins started or
 * stopped while the application runs are seen by the next document.
 */
public final class DefaultStatementParserRegistry implements StatementParserRegistry {

    private final System.Logger log = System.getLogger(DefaultStatementParserRegistry.class.getName());

    private final Supplier<List<StatementParser>> parsers;

    /** @throws IllegalArgumentException when two parsers share an id */
    public DefaultStatementParserRegistry(List<StatementParser> parsers) {
        List<StatementParser> fixed = distinct(List.copyOf(parsers));
        this.parsers = () -> fixed;
    }

    /** The parsers are asked for every document; two with the same id make that document fail. */
    public DefaultStatementParserRegistry(Supplier<List<StatementParser>> parsers) {
        this.parsers = parsers;
    }

    private static List<StatementParser> distinct(List<StatementParser> parsers) {
        Set<String> ids = new HashSet<>();
        for (StatementParser parser : parsers) {
            if (!ids.add(parser.id())) {
                throw new IllegalArgumentException("Two parsers share the id " + parser.id());
            }
        }
        return parsers;
    }

    /**
     * @throws UnsupportedStatementException if no parser recognizes the document
     * @throws AmbiguousStatementException   if more than one does (none is picked silently)
     */
    @Override
    public StatementParser select(ExtractedDocument document) {
        List<StatementParser> matches = distinct(parsers.get()).stream().filter(parser -> parser.supports(document)).toList();
        if (matches.isEmpty()) {
            log.log(System.Logger.Level.WARNING, "No parser recognizes the document");
            throw new UnsupportedStatementException();
        }
        if (matches.size() > 1) {
            log.log(System.Logger.Level.WARNING, "{0} parsers recognize the document", matches.size());
            throw new AmbiguousStatementException(matches.stream().map(StatementParser::id).toList());
        }
        log.log(System.Logger.Level.DEBUG, "Parser chosen: {0}", matches.getFirst().id());
        return matches.getFirst();
    }

    @Override
    public StatementParser byId(String parserId) {
        return parsers.get().stream().filter(parser -> parser.id().equals(parserId)).findFirst()
                .orElseThrow(UnsupportedStatementException::new);
    }

    /** The current revision of a parser; 0 when no parser has that id. */
    @Override
    public int revision(String parserId) {
        return parsers.get().stream().filter(parser -> parser.id().equals(parserId))
                .mapToInt(StatementParser::revision).findFirst().orElse(0);
    }

    @Override
    public Map<String, ParserFormat> formats() {
        Map<String, ParserFormat> formats = new HashMap<>();
        parsers.get().forEach(parser -> parser.format().ifPresent(format -> formats.putIfAbsent(parser.id(), format)));
        return Map.copyOf(formats);
    }

    @Override
    public List<Statement> parse(ExtractedDocument document) {
        return select(document).parse(document);
    }
}
