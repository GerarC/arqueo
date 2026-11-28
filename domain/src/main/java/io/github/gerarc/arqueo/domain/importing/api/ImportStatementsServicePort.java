package io.github.gerarc.arqueo.domain.importing.api;

import io.github.gerarc.arqueo.domain.importing.model.ImportReport;
import io.github.gerarc.arqueo.domain.importing.model.ImportRequest;

/** Imports statement PDFs into the store, idempotently by file hash. */
public interface ImportStatementsServicePort {

    /** Imports every file of the request and reports what happened to each. */
    ImportReport importStatements(ImportRequest request);
}
