package io.github.gerarc.arqueo.application.coverage.usecase;

import static io.github.gerarc.arqueo.domain.coverage.utils.constants.YearConstants.ALL_YEARS;
import io.github.gerarc.arqueo.domain.importing.api.ListRejectedDocumentsServicePort;
import io.github.gerarc.arqueo.domain.account.api.ListAccountAliasesServicePort;
import io.github.gerarc.arqueo.domain.account.api.ListAccountLinksServicePort;
import io.github.gerarc.arqueo.domain.statement.api.FindStatementOverviewsServicePort;
import java.util.Objects;
import io.github.gerarc.arqueo.application.coverage.utils.CoverageCalculator;
import io.github.gerarc.arqueo.application.coverage.utils.YearMembership;
import io.github.gerarc.arqueo.domain.coverage.api.GetYearOverviewServicePort;
import io.github.gerarc.arqueo.domain.coverage.model.*;
import io.github.gerarc.arqueo.domain.coverage.model.AccountCoverage;
import io.github.gerarc.arqueo.domain.coverage.model.AccountYear;
import io.github.gerarc.arqueo.domain.coverage.model.BalanceBreak;
import io.github.gerarc.arqueo.domain.coverage.model.CoverageReport;
import io.github.gerarc.arqueo.domain.coverage.model.CoveredDocument;
import io.github.gerarc.arqueo.domain.coverage.model.YearOverview;
import io.github.gerarc.arqueo.domain.importing.model.DocumentOverview;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Builds the view of one calendar year from the same coverage calculation as the full report, so the
 * year screen and the report never disagree. The coverage is computed over all statements and clipped to
 * the year afterwards, so a gap that starts in the previous year is still seen.
 */
public final class GetYearOverviewUseCase implements GetYearOverviewServicePort {

    private final FindStatementOverviewsServicePort statements;
    private final ListRejectedDocumentsServicePort documents;

    private final ListAccountAliasesServicePort accountAliases;
    private final ListAccountLinksServicePort accountLinks;

    public GetYearOverviewUseCase(
            FindStatementOverviewsServicePort statements, ListRejectedDocumentsServicePort documents, ListAccountAliasesServicePort accountAliases, ListAccountLinksServicePort accountLinks) {
        this.statements = Objects.requireNonNull(statements, "statements");
        this.documents = Objects.requireNonNull(documents, "documents");
        this.accountAliases = Objects.requireNonNull(accountAliases, "accountAliases");
        this.accountLinks = Objects.requireNonNull(accountLinks, "accountLinks");
    }

    @Override
    public YearOverview getYearOverview(int year) {
        List<StatementOverview> all = statements.findStatementOverviews();
        List<DocumentOverview> rejected = documents.listRejectedDocuments();
        CoverageReport report = CoverageCalculator.calculate(all, rejected);
        Map<UUID, String> aliases = accountAliases.listAccountAliases();
        Map<UUID, UUID> links = accountLinks.listAccountLinks();
        List<AccountYear> accountYears = report.accounts().stream()
                .map(coverage -> accountYear(coverage, year, aliases, links))
                .filter(accountYear -> !accountYear.statements().isEmpty())
                .toList();
        return new YearOverview(year, accountYears, rejected);
    }

    private static AccountYear accountYear(AccountCoverage coverage, int year, Map<UUID, String> aliases,
            Map<UUID, UUID> links) {
        List<DateRange> covered = coverage.covered().stream()
                .flatMap(range -> YearMembership.clip(range, year).stream()).toList();
        List<DateRange> gaps = coverage.gaps().stream()
                .flatMap(range -> YearMembership.clip(range, year).stream()).toList();
        List<BalanceBreak> breaks = coverage.balanceBreaks().stream()
                .filter(brk -> year == ALL_YEARS || brk.previousTo().getYear() == year || brk.nextFrom().getYear() == year)
                .toList();
        List<StatementPeriod> periods = coverage.documents().stream().map(CoveredDocument::period).toList();
        return new AccountYear(
                coverage.accountId(),
                coverage.account(),
                coverage.currency(),
                Optional.ofNullable(aliases.get(coverage.accountId())),
                Optional.ofNullable(links.get(coverage.accountId())),
                coverage.documents().stream()
                        .filter(document -> YearMembership.touches(document.period(), year))
                        .toList(),
                covered,
                gaps,
                breaks,
                YearMembership.coversYearEnd(periods, year));
    }
}
