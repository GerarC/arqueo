package io.github.gerarc.arqueo.application.importing.usecase;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.statement.model.SourceDocument;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import java.util.function.Function;

/** A parser stub that claims every document (or none) and returns or throws what it was given. */
final class FakeStatementParser implements StatementParser {

    private final String id;
    private final boolean supports;
    private final Function<ExtractedDocument, SourceDocument> parse;

    private FakeStatementParser(String id, boolean supports, Function<ExtractedDocument, SourceDocument> parse) {
        this.id = id;
        this.supports = supports;
        this.parse = parse;
    }

    static FakeStatementParser parsing(String id, SourceDocument document) {
        return new FakeStatementParser(id, true, unused -> document);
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
    public SourceDocument parse(ExtractedDocument document) {
        return parse.apply(document);
    }
}
