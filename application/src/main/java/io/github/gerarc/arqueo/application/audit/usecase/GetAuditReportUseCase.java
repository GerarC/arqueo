package io.github.gerarc.arqueo.application.audit.usecase;

import io.github.gerarc.arqueo.application.audit.utils.AuditCalculator;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.audit.api.GetAuditReportServicePort;
import io.github.gerarc.arqueo.domain.audit.model.AuditReport;
import io.github.gerarc.arqueo.domain.audit.spi.AuditQueryPort;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.movement.spi.MovementQueryPort;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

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
    public AuditReport getAuditReport(DateRange range, Set<UUID> accounts) {
        Objects.requireNonNull(range, "range");
        Set<UUID> scope = Set.copyOf(Objects.requireNonNull(accounts, "accounts"));
        boolean everything = scope.isEmpty();
        List<StatementOverview> overviews = statements.findOverviews().stream()
                .filter(overview -> everything || scope.contains(overview.accountId())).toList();
        List<StatementLine> lines = movements.findLines(Optional.empty(), range).stream()
                .filter(line -> everything || scope.contains(line.accountId())).toList();
        // Documents are limited to those that hold a statement of the accounts; the rest cannot be attributed.
        // The balance of a fund or a portfolio moves with prices between rows, so it is not checked row by row.
        Set<UUID> revalued = overviews.stream()
                .filter(overview -> overview.account().kind() == AccountKind.INVESTMENT_FUND
                        || overview.account().kind() == AccountKind.BROKERAGE)
                .map(StatementOverview::accountId).collect(Collectors.toSet());
        List<StatementLine> checkedForJumps = lines.stream()
                .filter(line -> !revalued.contains(line.accountId())).toList();
        Set<String> hashes = overviews.stream().map(StatementOverview::sha256).collect(Collectors.toSet());
        return new AuditReport(
                audit.findDocuments().stream().filter(document -> everything || hashes.contains(document.sha256()))
                        .toList(),
                audit.findIssues().stream().filter(issue -> everything || hashes.contains(issue.sha256())).toList(),
                AuditCalculator.statementChecks(overviews, lines, range),
                AuditCalculator.balanceJumps(checkedForJumps),
                AuditCalculator.duplicates(lines, range),
                audit.findUnclassified(range).stream()
                        .filter(movement -> everything || scope.contains(movement.accountId())).toList(),
                audit.findWithoutLiveSource().stream()
                        .filter(movement -> everything || scope.contains(movement.accountId())).toList());
    }
}
