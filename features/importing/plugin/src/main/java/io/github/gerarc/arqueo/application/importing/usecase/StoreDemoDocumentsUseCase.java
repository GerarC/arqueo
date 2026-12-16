package io.github.gerarc.arqueo.application.importing.usecase;

import io.github.gerarc.arqueo.domain.importing.api.StoreDemoDocumentsServicePort;
import io.github.gerarc.arqueo.domain.importing.model.DemoDocuments;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentCommandPort;

import java.util.Objects;

/** Writes the invented demo documents with the same write port a real import uses. */
public final class StoreDemoDocumentsUseCase implements StoreDemoDocumentsServicePort {

    private final DocumentCommandPort documents;

    public StoreDemoDocumentsUseCase(DocumentCommandPort documents) {
        this.documents = Objects.requireNonNull(documents, "documents");
    }

    @Override
    public void storeDemoDocuments(DemoDocuments demo) {
        demo.imported().forEach(documents::saveImported);
        demo.rejected().forEach(documents::saveRejected);
    }
}
