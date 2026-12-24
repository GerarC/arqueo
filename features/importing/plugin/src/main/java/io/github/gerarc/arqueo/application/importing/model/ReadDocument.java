package io.github.gerarc.arqueo.application.importing.model;

import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;

import java.util.List;

/** A document a parser read; the statements are not empty and not yet reconciliation-checked. */
public record ReadDocument(String sha256, StatementParser parser, List<Statement> statements)
        implements DocumentReading {
}
