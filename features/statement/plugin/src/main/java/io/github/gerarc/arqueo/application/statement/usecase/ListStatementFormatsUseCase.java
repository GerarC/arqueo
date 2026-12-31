package io.github.gerarc.arqueo.application.statement.usecase;

import io.github.gerarc.arqueo.application.statement.service.StatementParserRegistry;
import io.github.gerarc.arqueo.domain.statement.api.ListStatementFormatsServicePort;
import io.github.gerarc.arqueo.domain.statement.model.ParserFormat;

import java.util.Map;
import java.util.Objects;

/** What each parser now running reads, by parser id. */
public final class ListStatementFormatsUseCase implements ListStatementFormatsServicePort {

    private final StatementParserRegistry registry;

    public ListStatementFormatsUseCase(StatementParserRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry");
    }

    @Override
    public Map<String, ParserFormat> listStatementFormats() {
        return registry.formats();
    }
}
