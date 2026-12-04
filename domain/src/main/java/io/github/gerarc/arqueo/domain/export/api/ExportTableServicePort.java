package io.github.gerarc.arqueo.domain.export.api;

import io.github.gerarc.arqueo.domain.export.model.TabularExport;

import java.nio.file.Path;

/** Exports a table to a file. */
public interface ExportTableServicePort {

    void exportTable(Path target, TabularExport table);
}
