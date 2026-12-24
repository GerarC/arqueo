package io.github.gerarc.arqueo.application.importing.model;

import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;

/** A file that could not be read; its outcome is already recorded. */
public record UnreadDocument(FileImportResult result) implements DocumentReading {
}
