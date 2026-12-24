package io.github.gerarc.arqueo.domain.statement.api;

/** The current revision of a parser; 0 when no parser has that id. */
public interface GetParserRevisionServicePort {

    int getParserRevision(String parserId);
}
