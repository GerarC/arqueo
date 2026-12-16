package io.github.gerarc.arqueo.domain.statement.spi;

import java.util.List;

/**
 * The statement parsers available right now: the ones plugins contributed to the statement parser extension point, as
 * they come and go. The statements plugin provides it.
 */
public interface StatementParserCatalog {

    /** The parsers of the running plugins, in the order they were contributed. */
    List<StatementParser> parsers();
}
