package io.github.gerarc.arqueo.application.coverage.usecase;

import io.github.gerarc.arqueo.domain.account.api.ListAccountAliasesServicePort;
import io.github.gerarc.arqueo.domain.account.api.ListAccountLinksServicePort;
import io.github.gerarc.arqueo.domain.statement.api.FindStatementOverviewsServicePort;
import java.util.Objects;
import io.github.gerarc.arqueo.application.coverage.utils.YearMembership;
import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.coverage.api.ListYearsServicePort;
import io.github.gerarc.arqueo.domain.coverage.model.YearEntry;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;

import java.util.*;

import static io.github.gerarc.arqueo.application.coverage.utils.constants.ListYearsUseCaseConstants.BY_ACCOUNT;

/** Lists the years that have stored statements, newest first, with the accounts of each year. */
public final class ListYearsUseCase implements ListYearsServicePort {

    private final FindStatementOverviewsServicePort statements;

    private final ListAccountAliasesServicePort accountAliases;
    private final ListAccountLinksServicePort accountLinks;

    public ListYearsUseCase(FindStatementOverviewsServicePort statements, ListAccountAliasesServicePort accountAliases, ListAccountLinksServicePort accountLinks) {
        this.statements = Objects.requireNonNull(statements, "statements");
        this.accountAliases = Objects.requireNonNull(accountAliases, "accountAliases");
        this.accountLinks = Objects.requireNonNull(accountLinks, "accountLinks");
    }

    @Override
    public List<YearEntry> listYears() {
        Map<UUID, String> aliases = accountAliases.listAccountAliases();
        Map<UUID, UUID> links = accountLinks.listAccountLinks();
        Map<Integer, Map<UUID, AccountSummary>> byYear = new TreeMap<>(Comparator.reverseOrder());
        for (StatementOverview statement : statements.findStatementOverviews()) {
            for (int year : YearMembership.yearsOf(statement.period())) {
                byYear.computeIfAbsent(year, _ -> new LinkedHashMap<>())
                        .putIfAbsent(statement.accountId(),
                                new AccountSummary(statement.accountId(), statement.account(),
                                        Optional.ofNullable(aliases.get(statement.accountId())),
                                        Optional.ofNullable(links.get(statement.accountId()))));
            }
        }
        return byYear.entrySet().stream()
                .map(entry -> new YearEntry(entry.getKey(), entry.getValue().values().stream()
                        .sorted(Comparator.comparing(AccountSummary::account, BY_ACCOUNT))
                        .toList()))
                .toList();
    }
}
