package io.github.gerarc.arqueo.application.importing.service;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import java.nio.file.Path;

/** Reads a PDF, trying the passwords the user has when it is protected. */
public interface ProtectedPdfOpener {

    /** @throws io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException when it cannot be read */
    ExtractedDocument extract(Path file);
}
