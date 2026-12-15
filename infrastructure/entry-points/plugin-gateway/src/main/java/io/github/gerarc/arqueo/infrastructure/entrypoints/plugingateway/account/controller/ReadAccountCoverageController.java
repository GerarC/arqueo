package io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.account.controller;

import io.github.gerarc.arqueo.domain.coverage.api.GetYearOverviewServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.account.api.ReadAccountCoverageServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.account.model.AccountCoverageInfo;
import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.account.mapper.AccountCoverageInfoMapper;

import java.util.List;

/** What a plugin sees of the coverage of the accounts. */
public final class ReadAccountCoverageController implements ReadAccountCoverageServicePort {

    private final GetYearOverviewServicePort yearOverview;

    public ReadAccountCoverageController(GetYearOverviewServicePort yearOverview) {
        this.yearOverview = yearOverview;
    }

    @Override
    public List<AccountCoverageInfo> coverage(int year) {
        return yearOverview.getYearOverview(year).accounts().stream().map(AccountCoverageInfoMapper::toContract)
                .toList();
    }
}
