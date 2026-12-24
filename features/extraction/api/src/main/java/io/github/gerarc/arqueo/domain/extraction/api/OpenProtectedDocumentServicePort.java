package io.github.gerarc.arqueo.domain.extraction.api;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import java.nio.file.Path;

/** The content of a PDF, trying the known passwords and then asking the user. */
public interface OpenProtectedDocumentServicePort {

    ExtractedDocument openProtectedDocument(Path file);
}
