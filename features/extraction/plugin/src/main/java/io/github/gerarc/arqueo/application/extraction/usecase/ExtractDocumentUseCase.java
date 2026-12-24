package io.github.gerarc.arqueo.application.extraction.usecase;

import io.github.gerarc.arqueo.domain.extraction.api.ExtractDocumentServicePort;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfTextExtractor;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;

/** The content of a PDF that needs no password. */
public final class ExtractDocumentUseCase implements ExtractDocumentServicePort {

    private final PdfTextExtractor extractor;

    public ExtractDocumentUseCase(PdfTextExtractor extractor) {
        this.extractor = Objects.requireNonNull(extractor, "extractor");
    }

    @Override
    public ExtractedDocument extractDocument(Path file) {
        return extractor.extract(file, Optional.empty());
    }
}
