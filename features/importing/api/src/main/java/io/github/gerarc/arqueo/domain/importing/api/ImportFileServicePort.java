package io.github.gerarc.arqueo.domain.importing.api;

import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;

/** Imports one file that is not a PDF with the importer the user chose. */
public interface ImportFileServicePort {

    /** Never throws for a bad file: the result says what happened. A statement that does not reconcile is never stored. */
    FileImportResult importFile(String importerId, byte[] content);
}
