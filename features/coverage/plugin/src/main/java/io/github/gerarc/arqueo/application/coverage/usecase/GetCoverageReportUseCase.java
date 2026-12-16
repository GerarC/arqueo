package io.github.gerarc.arqueo.application.coverage.usecase;

import io.github.gerarc.arqueo.application.coverage.utils.CoverageCalculator;
import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import io.github.gerarc.arqueo.domain.coverage.model.CoverageReport;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentQueryPort;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;

/** Builds the coverage report from the stored statements and the documents that were rejected. */
public final class GetCoverageReportUseCase implements GetCoverageReportServicePort {

    private final StatementQueryPort statements;
    private final DocumentQueryPort documents;

    public GetCoverageReportUseCase(StatementQueryPort statements, DocumentQueryPort documents) {
        this.statements = statements;
        this.documents = documents;
    }

    @Override
    public CoverageReport getCoverageReport() {
        return CoverageCalculator.calculate(statements.findOverviews(), documents.findRejected());
    }
}
