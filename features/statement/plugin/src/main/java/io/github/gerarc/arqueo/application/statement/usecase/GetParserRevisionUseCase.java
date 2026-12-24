package io.github.gerarc.arqueo.application.statement.usecase;

import io.github.gerarc.arqueo.application.statement.service.StatementParserRegistry;
import io.github.gerarc.arqueo.domain.statement.api.GetParserRevisionServicePort;
import java.util.Objects;

/** The current revision of a parser; 0 when no parser has that id. */
public final class GetParserRevisionUseCase implements GetParserRevisionServicePort {

    private final StatementParserRegistry registry;

    public GetParserRevisionUseCase(StatementParserRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry");
    }

    @Override
    public int getParserRevision(String parserId) {
        return registry.revision(parserId);
    }
}
