package io.github.gerarc.arqueo.domain.extraction.api;

import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import java.nio.file.Path;

/** The content of a PDF that needs no password. */
public interface ExtractDocumentServicePort {

    ExtractedDocument extractDocument(Path file);
}
