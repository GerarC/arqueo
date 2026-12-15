package io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.account.mapper;

import io.github.gerarc.arqueo.domain.coverage.model.AccountYear;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.pluginapi.domain.account.model.AccountCoverageInfo;
import io.github.gerarc.arqueo.pluginapi.domain.account.model.PeriodInfo;

import java.util.List;

/** Turns the year of an account into what a plugin sees. */
public final class AccountCoverageInfoMapper {

    private AccountCoverageInfoMapper() {
    }

    public static AccountCoverageInfo toContract(AccountYear account) {
        return new AccountCoverageInfo(account.account().institution().code(), account.account().last4(),
                account.currency().getCurrencyCode(), periods(account.covered()), periods(account.gaps()));
    }

    private static List<PeriodInfo> periods(List<DateRange> ranges) {
        return ranges.stream().map(range -> new PeriodInfo(range.from(), range.to())).toList();
    }
}
