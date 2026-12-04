package io.github.gerarc.arqueo.application.statement.utils;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.statement.exception.AmbiguousStatementException;
import io.github.gerarc.arqueo.domain.statement.exception.UnsupportedStatementException;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Picks the parser strategy that recognizes a document (ADR 0012). The strategies are handed in by the
 * composition root, so adding a format never changes this class.
 */
public final class StatementParserRegistry {

    private final System.Logger log = System.getLogger(StatementParserRegistry.class.getName());

    private final List<StatementParser> parsers;

    public StatementParserRegistry(List<StatementParser> parsers) {
        Set<String> ids = new HashSet<>();
        for (StatementParser parser : parsers) {
            if (!ids.add(parser.id())) {
                throw new IllegalArgumentException("Two parsers share the id " + parser.id());
            }
        }
        this.parsers = List.copyOf(parsers);
    }

    /**
     * @throws UnsupportedStatementException if no parser recognizes the document
     * @throws AmbiguousStatementException   if more than one does (none is picked silently)
     */
    public StatementParser select(ExtractedDocument document) {
        List<StatementParser> matches = parsers.stream().filter(parser -> parser.supports(document)).toList();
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

    public List<Statement> parse(ExtractedDocument document) {
        return select(document).parse(document);
    }
}
