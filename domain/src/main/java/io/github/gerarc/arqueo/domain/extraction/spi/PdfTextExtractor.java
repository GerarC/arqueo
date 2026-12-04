package io.github.gerarc.arqueo.domain.extraction.spi;

import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;

import java.nio.file.Path;

/** Extracts the words of a PDF together with their coordinates. */
public interface PdfTextExtractor {

    /**
     * Reads the file. Protected files are opened with the passwords the provider supplies.
     *
     * @throws PdfExtractionException if the file cannot be opened or read
     */
    ExtractedDocument extract(Path file, PdfPasswordProvider passwords);
}
