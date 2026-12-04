package io.github.gerarc.arqueo.application.importing.usecase;

import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfTextExtractor;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Returns, per file, the prepared document or throws the prepared exception. Counts the calls, so tests
 * can prove that a file was (or was not) read.
 */
final class FakePdfTextExtractor implements PdfTextExtractor {

    private final Map<Path, Object> outcomes = new HashMap<>();
    private int calls;

    FakePdfTextExtractor prepare(Path file, ExtractedDocument document) {
        outcomes.put(file, document);
        return this;
    }

    FakePdfTextExtractor fail(Path file, PdfExtractionException failure) {
        outcomes.put(file, failure);
        return this;
    }

    int calls() {
        return calls;
    }

    @Override
    public ExtractedDocument extract(Path file, PdfPasswordProvider passwords) {
        calls++;
        Object outcome = outcomes.get(file);
        if (outcome == null) {
            throw new IllegalStateException("no prepared outcome for " + file);
        }
        if (outcome instanceof PdfExtractionException failure) {
            throw failure;
        }
        return (ExtractedDocument) outcome;
    }
}
