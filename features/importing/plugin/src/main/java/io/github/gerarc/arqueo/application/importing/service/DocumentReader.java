package io.github.gerarc.arqueo.application.importing.service;

import io.github.gerarc.arqueo.application.importing.model.DocumentReading;
import io.github.gerarc.arqueo.domain.importing.model.SourceFile;

/** Extracts the text of a PDF, chooses its parser and parses it. */
public interface DocumentReader {

    DocumentReading read(SourceFile file);
}
