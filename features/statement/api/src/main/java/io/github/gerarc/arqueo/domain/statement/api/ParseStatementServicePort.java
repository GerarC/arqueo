package io.github.gerarc.arqueo.domain.statement.api;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import java.util.List;

/** Reads and reconciles a document with a parser. */
public interface ParseStatementServicePort {

    List<Statement> parseStatement(String parserId, ExtractedDocument document);
}
