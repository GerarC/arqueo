package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.model;

import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;

import java.nio.file.Path;

/** One finished file; the name is kept in memory for display only. */
public record Entry(int position, String fileName, Path source, FileImportResult result) {
}
