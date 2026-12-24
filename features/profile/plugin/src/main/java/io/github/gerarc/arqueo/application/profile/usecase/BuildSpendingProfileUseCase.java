package io.github.gerarc.arqueo.application.profile.usecase;

import io.github.gerarc.arqueo.domain.analytics.api.SummarizeFlowsServicePort;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.profile.api.BuildSpendingProfileServicePort;
import io.github.gerarc.arqueo.domain.profile.model.FinancialProfile;
import io.github.gerarc.arqueo.domain.profile.utils.ProfileCalculator;
import java.util.List;
import java.util.Objects;

/** The profile of movements the caller has already read, without net worth. */
public final class BuildSpendingProfileUseCase implements BuildSpendingProfileServicePort {

    private final SummarizeFlowsServicePort summaries;

    public BuildSpendingProfileUseCase(SummarizeFlowsServicePort summaries) {
        this.summaries = Objects.requireNonNull(summaries, "summaries");
    }

    @Override
    public FinancialProfile buildSpendingProfile(SummaryQuery query, List<FlowRow> rows) {
        return ProfileCalculator.calculate(query, summaries.summarizeFlows(query, rows), rows, List.of());
    }
}
