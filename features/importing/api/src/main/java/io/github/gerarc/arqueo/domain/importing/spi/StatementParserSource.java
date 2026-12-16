package io.github.gerarc.arqueo.domain.importing.spi;

import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;

import java.util.List;

/** The parsers to try on a document right now: the bundled ones and the ones of the running user plugins. */
public interface StatementParserSource {

    List<StatementParser> parsers();
}
