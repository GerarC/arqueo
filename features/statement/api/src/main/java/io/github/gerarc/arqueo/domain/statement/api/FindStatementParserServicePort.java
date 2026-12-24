package io.github.gerarc.arqueo.domain.statement.api;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.statement.model.ParserInfo;

/** The one parser that recognizes a document; none or several is an error. */
public interface FindStatementParserServicePort {

    ParserInfo findStatementParser(ExtractedDocument document);
}
