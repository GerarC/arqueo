package io.github.gerarc.arqueo.domain.importing.api;

import io.github.gerarc.arqueo.domain.importing.model.DemoDocuments;

/**
 * Stores invented documents for the demo mode, through the same write port as a real import, so the demo exercises
 * the same read path as real data. Only ever used on a throwaway demo database.
 */
public interface StoreDemoDocumentsServicePort {

    void storeDemoDocuments(DemoDocuments documents);
}
