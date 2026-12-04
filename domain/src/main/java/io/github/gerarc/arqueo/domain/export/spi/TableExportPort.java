package io.github.gerarc.arqueo.domain.export.spi;

import io.github.gerarc.arqueo.domain.export.model.TabularExport;

import java.nio.file.Path;

/** Writes a table to a file the user chose. */
public interface TableExportPort {

    /**
     * Writes the table to the file, replacing it when it exists (the user already confirmed that when choosing it).
     *
     * @throws io.github.gerarc.arqueo.domain.export.exception.ExportException when the file cannot be written
     */
    void write(Path target, TabularExport table);
}
