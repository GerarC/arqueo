package io.github.gerarc.arqueo.application.importing.usecase;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;

import java.util.List;
import java.util.function.Function;

/** A parser stub that claims every document (or none) and returns or throws what it was given. */
final class FakeStatementParser implements StatementParser {

    private final String id;
    private final boolean supports;
    private final Function<ExtractedDocument, List<Statement>> parse;

    private FakeStatementParser(String id, boolean supports, Function<ExtractedDocument, List<Statement>> parse) {
        this.id = id;
        this.supports = supports;
        this.parse = parse;
    }

    /** Returns one statement per argument, in the order given (the ordinal of each one). */
    static FakeStatementParser parsing(String id, Statement... statements) {
        List<Statement> result = List.of(statements);
        return new FakeStatementParser(id, true, unused -> result);
    }

    /** Returns an empty result, which the import must report as a failure. */
    static FakeStatementParser parsingNothing(String id) {
        return new FakeStatementParser(id, true, unused -> List.of());
    }

    static FakeStatementParser failing(String id, RuntimeException failure) {
        return new FakeStatementParser(id, true, document -> {
            throw failure;
        });
    }

    static FakeStatementParser notSupporting(String id) {
        return new FakeStatementParser(id, false, document -> {
            throw new IllegalStateException("must not be asked to parse");
        });
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public boolean supports(ExtractedDocument document) {
        return supports;
    }

    @Override
    public List<Statement> parse(ExtractedDocument document) {
        return parse.apply(document);
    }
}
