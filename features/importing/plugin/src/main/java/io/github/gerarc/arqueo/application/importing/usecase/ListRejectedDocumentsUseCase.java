package io.github.gerarc.arqueo.application.importing.usecase;

import io.github.gerarc.arqueo.domain.importing.api.ListRejectedDocumentsServicePort;
import io.github.gerarc.arqueo.domain.importing.model.DocumentOverview;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentQueryPort;
import java.util.List;
import java.util.Objects;

/** The documents that failed or are unsupported. */
public final class ListRejectedDocumentsUseCase implements ListRejectedDocumentsServicePort {

    private final DocumentQueryPort queries;

    public ListRejectedDocumentsUseCase(DocumentQueryPort queries) {
        this.queries = Objects.requireNonNull(queries, "queries");
    }

    @Override
    public List<DocumentOverview> listRejectedDocuments() {
        return queries.findRejected();
    }
}
