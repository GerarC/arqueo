package io.github.gerarc.arqueo.application.statement.usecase;

import io.github.gerarc.arqueo.application.statement.service.StatementParserRegistry;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.statement.api.ParseStatementServicePort;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import java.util.List;
import java.util.Objects;

/** Reads and reconciles a document with a parser. */
public final class ParseStatementUseCase implements ParseStatementServicePort {

    private final StatementParserRegistry registry;

    public ParseStatementUseCase(StatementParserRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry");
    }

    @Override
    public List<Statement> parseStatement(String parserId, ExtractedDocument document) {
        return registry.byId(parserId).parse(document);
    }
}
