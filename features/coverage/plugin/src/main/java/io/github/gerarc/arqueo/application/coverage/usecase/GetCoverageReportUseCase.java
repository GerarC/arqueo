package io.github.gerarc.arqueo.application.coverage.usecase;

import io.github.gerarc.arqueo.domain.importing.api.ListRejectedDocumentsServicePort;
import io.github.gerarc.arqueo.domain.statement.api.FindStatementOverviewsServicePort;
import java.util.Objects;
import io.github.gerarc.arqueo.application.coverage.utils.CoverageCalculator;
import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import io.github.gerarc.arqueo.domain.coverage.model.CoverageReport;

/** Builds the coverage report from the stored statements and the documents that were rejected. */
public final class GetCoverageReportUseCase implements GetCoverageReportServicePort {

    private final FindStatementOverviewsServicePort statements;
    private final ListRejectedDocumentsServicePort documents;

    public GetCoverageReportUseCase(FindStatementOverviewsServicePort statements, ListRejectedDocumentsServicePort documents) {
        this.statements = Objects.requireNonNull(statements, "statements");
        this.documents = Objects.requireNonNull(documents, "documents");
    }

    @Override
    public CoverageReport getCoverageReport() {
        return CoverageCalculator.calculate(statements.findStatementOverviews(), documents.listRejectedDocuments());
    }
}
