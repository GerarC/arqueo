package io.github.gerarc.arqueo.application.statement.utils;

import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParserCatalog;
import io.github.gerarc.arqueo.kernelapi.extension.spi.ContributionListener;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** The parsers contributed to the statement parser extension point, kept up to date as plugins start and stop. */
public final class LiveStatementParserCatalog implements StatementParserCatalog, ContributionListener<StatementParser> {

    private final List<StatementParser> parsers = new CopyOnWriteArrayList<>();

    @Override
    public void added(StatementParser parser) {
        parsers.add(parser);
    }

    @Override
    public void removed(StatementParser parser) {
        parsers.remove(parser);
    }

    @Override
    public List<StatementParser> parsers() {
        return List.copyOf(parsers);
    }
}
