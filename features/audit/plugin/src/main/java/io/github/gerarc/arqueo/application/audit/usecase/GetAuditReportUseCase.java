package io.github.gerarc.arqueo.application.audit.usecase;

import io.github.gerarc.arqueo.domain.movement.api.ListStatementLinesServicePort;
import io.github.gerarc.arqueo.domain.statement.api.FindStatementOverviewsServicePort;
import java.util.Objects;
import io.github.gerarc.arqueo.application.audit.utils.helpers.AuditCalculator;
import io.github.gerarc.arqueo.domain.audit.api.GetAuditReportServicePort;
import io.github.gerarc.arqueo.domain.audit.model.AuditDocument;
import io.github.gerarc.arqueo.domain.audit.model.AuditIssue;
import io.github.gerarc.arqueo.domain.audit.model.AuditReport;
import io.github.gerarc.arqueo.domain.audit.model.FlaggedMovement;
import io.github.gerarc.arqueo.domain.audit.spi.AuditQueryPort;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Builds the audit from the stored documents, statements and movements.
 */
public final class GetAuditReportUseCase implements GetAuditReportServicePort {

    private final AuditQueryPort audit;
    private final FindStatementOverviewsServicePort statements;
    private final ListStatementLinesServicePort movements;

    public GetAuditReportUseCase(AuditQueryPort audit, FindStatementOverviewsServicePort statements, ListStatementLinesServicePort movements) {
        this.audit = Objects.requireNonNull(audit, "audit");
        this.statements = Objects.requireNonNull(statements, "statements");
        this.movements = Objects.requireNonNull(movements, "movements");
    }

    @Override
    public AuditReport getAuditReport(DateRange range, Set<UUID> accounts) {
        Objects.requireNonNull(range, "range");
        Set<UUID> scope = Set.copyOf(Objects.requireNonNull(accounts, "accounts"));
        boolean everything = scope.isEmpty();
        Predicate<UUID> inScope = id -> everything || scope.contains(id);

        List<StatementOverview> overviews = statements.findStatementOverviews().stream()
                .filter(o -> inScope.test(o.accountId())).toList();
        List<StatementLine> lines = movements.listStatementLines(Optional.empty(), range).stream()
                .filter(l -> inScope.test(l.accountId())).toList();

        // The balance of a fund or a portfolio moves with prices between rows, so it is not checked row by row.
        Set<UUID> revalued = overviews.stream()
                .filter(o -> o.account().kind().isRevalued())
                .map(StatementOverview::accountId)
                .collect(Collectors.toSet());
        List<StatementLine> checkedForJumps = lines.stream()
                .filter(l -> !revalued.contains(l.accountId())).toList();

        // Documents are limited to those that hold a statement of the accounts; the rest cannot be attributed.
        Set<String> hashes = overviews.stream()
                .map(StatementOverview::sha256)
                .collect(Collectors.toSet());
        Predicate<String> inDocuments = hash -> everything || hashes.contains(hash);

        List<AuditDocument> documents = audit.findDocuments().stream().filter(d -> inDocuments.test(d.sha256())).toList();
        List<AuditIssue> issues = audit.findIssues().stream().filter(i -> inDocuments.test(i.sha256())).toList();
        List<FlaggedMovement> unclassified = audit.findUnclassified(range).stream().filter(m -> inScope.test(m.accountId())).toList();
        List<FlaggedMovement> withoutLiveSource = audit.findWithoutLiveSource().stream().filter(m -> inScope.test(m.accountId())).toList();

        return new AuditReport(
                documents,
                issues,
                AuditCalculator.statementChecks(overviews, lines, range),
                AuditCalculator.balanceJumps(checkedForJumps),
                AuditCalculator.duplicates(lines, range),
                unclassified,
                withoutLiveSource);
    }
}
