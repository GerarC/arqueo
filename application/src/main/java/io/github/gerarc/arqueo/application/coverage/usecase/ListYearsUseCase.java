package io.github.gerarc.arqueo.application.coverage.usecase;

import io.github.gerarc.arqueo.application.coverage.utils.YearMembership;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.account.spi.AccountQueryPort;
import io.github.gerarc.arqueo.domain.coverage.api.ListYearsServicePort;
import io.github.gerarc.arqueo.domain.coverage.model.YearEntry;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;

/** Lists the years that have stored statements, newest first, with the accounts of each year. */
public final class ListYearsUseCase implements ListYearsServicePort {

    private static final Comparator<Account> BY_ACCOUNT = Comparator
            .comparing((Account a) -> a.institution().code())
            .thenComparing(a -> a.kind().name())
            .thenComparing(Account::last4)
            .thenComparing(Account::numberHash);

    private final StatementQueryPort statements;

    private final AccountQueryPort accounts;

    public ListYearsUseCase(StatementQueryPort statements, AccountQueryPort accounts) {
        this.statements = statements;
        this.accounts = accounts;
    }

    @Override
    public List<YearEntry> listYears() {
        Map<UUID, String> aliases = accounts.findAliases();
        Map<UUID, UUID> links = accounts.findLinks();
        Map<Integer, Map<UUID, AccountSummary>> byYear = new TreeMap<>(Comparator.reverseOrder());
        for (StatementOverview statement : statements.findOverviews()) {
            for (int year : YearMembership.yearsOf(statement.period())) {
                byYear.computeIfAbsent(year, y -> new LinkedHashMap<>())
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
