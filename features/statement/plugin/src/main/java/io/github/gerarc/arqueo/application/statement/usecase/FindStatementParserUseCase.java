package io.github.gerarc.arqueo.application.statement.usecase;

import io.github.gerarc.arqueo.application.statement.service.StatementParserRegistry;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.statement.api.FindStatementParserServicePort;
import io.github.gerarc.arqueo.domain.statement.model.ParserInfo;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import java.util.Objects;

/** The one parser that recognizes a document; none or several is an error. */
public final class FindStatementParserUseCase implements FindStatementParserServicePort {

    private final StatementParserRegistry registry;

    public FindStatementParserUseCase(StatementParserRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry");
    }

    @Override
    public ParserInfo findStatementParser(ExtractedDocument document) {
        StatementParser parser = registry.select(document);
        return new ParserInfo(parser.id(), parser.revision());
    }
}
