package io.github.gerarc.arqueo.domain.extraction.spi;

import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;

import java.nio.file.Path;
import java.util.Optional;

/** Extracts the words of a PDF together with their coordinates. */
public interface PdfTextExtractor {

    /**
     * Reads the file once. Which passwords to try, and in what order, is decided by the caller.
     *
     * @param password the password to open a protected file with, wiped after this call; empty to open it without one
     * @throws PdfExtractionException if the file cannot be opened or read: {@code PASSWORD_REQUIRED} when it is
     *                                protected and no password was given, {@code WRONG_PASSWORD} when the given one
     *                                does not open it
     */
    ExtractedDocument extract(Path file, Optional<char[]> password);
}
