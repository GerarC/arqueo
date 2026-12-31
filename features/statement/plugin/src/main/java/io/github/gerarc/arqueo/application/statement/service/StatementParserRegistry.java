package io.github.gerarc.arqueo.application.statement.service;

import java.util.Map;
import io.github.gerarc.arqueo.domain.statement.model.ParserFormat;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import java.util.List;

/** Picks the parser of a document, among the ones the plugins contribute. */
public interface StatementParserRegistry {

    /** The one parser that recognizes the document; none or several is an error. */
    StatementParser select(ExtractedDocument document);

    /** The parser with that id; an error when it is gone. */
    StatementParser byId(String parserId);

    /** The current revision of a parser; 0 when no parser has that id. */
    int revision(String parserId);

    /** What each parser that declares it reads, by parser id. */
    Map<String, ParserFormat> formats();

    List<Statement> parse(ExtractedDocument document);
}
