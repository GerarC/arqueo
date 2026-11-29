package io.github.gerarc.arqueo.application.audit.usecase;

import io.github.gerarc.arqueo.application.audit.utils.AuditCalculator;
import io.github.gerarc.arqueo.domain.audit.api.GetAuditReportServicePort;
import io.github.gerarc.arqueo.domain.audit.model.AuditReport;
import io.github.gerarc.arqueo.domain.audit.spi.AuditQueryPort;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.movement.spi.MovementQueryPort;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Builds the audit from the stored documents, statements and movements. */
public final class GetAuditReportUseCase implements GetAuditReportServicePort {

    private final AuditQueryPort audit;
    private final StatementQueryPort statements;
    private final MovementQueryPort movements;

    public GetAuditReportUseCase(AuditQueryPort audit, StatementQueryPort statements, MovementQueryPort movements) {
        this.audit = Objects.requireNonNull(audit, "audit");
        this.statements = Objects.requireNonNull(statements, "statements");
        this.movements = Objects.requireNonNull(movements, "movements");
    }

    @Override
    public AuditReport getAuditReport(DateRange range) {
        Objects.requireNonNull(range, "range");
        List<StatementLine> lines = movements.findLines(Optional.empty(), range);
        return new AuditReport(
                audit.findDocuments(),
                audit.findIssues(),
                AuditCalculator.statementChecks(statements.findOverviews(), lines, range),
                AuditCalculator.balanceJumps(lines),
                AuditCalculator.duplicates(lines, range),
                audit.findUnclassified(range),
                audit.findWithoutLiveSource());
    }
}
