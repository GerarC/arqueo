package io.github.gerarc.arqueo.application.analytics.plugin;

import io.github.gerarc.arqueo.application.analytics.usecase.GetAccountFiguresUseCase;
import io.github.gerarc.arqueo.domain.analytics.api.GetAccountFiguresServicePort;
import io.github.gerarc.arqueo.application.analytics.usecase.GetSmallSpendingUseCase;
import io.github.gerarc.arqueo.domain.analytics.api.GetSmallSpendingServicePort;
import io.github.gerarc.arqueo.application.analytics.usecase.SummarizeFlowsUseCase;
import io.github.gerarc.arqueo.domain.analytics.api.SummarizeFlowsServicePort;
import io.github.gerarc.arqueo.application.analytics.usecase.ListFlowRowsUseCase;
import io.github.gerarc.arqueo.domain.analytics.api.ListFlowRowsServicePort;
import io.github.gerarc.arqueo.application.analytics.usecase.GetBankCostReportUseCase;
import io.github.gerarc.arqueo.application.analytics.usecase.GetBehaviourReportUseCase;
import io.github.gerarc.arqueo.application.analytics.usecase.GetCardReportUseCase;
import io.github.gerarc.arqueo.application.analytics.usecase.GetRecurringReportUseCase;
import io.github.gerarc.arqueo.application.analytics.usecase.GetSummaryReportUseCase;
import io.github.gerarc.arqueo.application.analytics.extension.SummaryEntitySource;
import io.github.gerarc.arqueo.domain.analytics.api.GetBankCostReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.api.GetBehaviourReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.api.GetCardReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.api.GetRecurringReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.api.GetSummaryReportServicePort;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_SOURCE;

/** System plugin "analytics": builds the use cases of the feature and offers them as services. */
public final class AnalyticsPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("analytics", "1", "Analytics");
    }

    @Override
    public void configure(Registry registry) {
        registry.provide(SummarizeFlowsServicePort.class)
                .with(SummarizeFlowsUseCase.class);
        registry.provide(ListFlowRowsServicePort.class)
                .with(ListFlowRowsUseCase.class);
        registry.provide(GetSummaryReportServicePort.class)
                .with(GetSummaryReportUseCase.class);
        registry.provide(GetBehaviourReportServicePort.class)
                .with(GetBehaviourReportUseCase.class);
        registry.provide(GetSmallSpendingServicePort.class)
                .with(GetSmallSpendingUseCase.class);
        registry.provide(GetAccountFiguresServicePort.class)
                .with(GetAccountFiguresUseCase.class);
        registry.provide(GetRecurringReportServicePort.class)
                .with(GetRecurringReportUseCase.class);
        registry.provide(GetCardReportServicePort.class)
                .with(GetCardReportUseCase.class);
        registry.provide(GetBankCostReportServicePort.class)
                .with(GetBankCostReportUseCase.class);
        registry.contribute(ENTITY_SOURCE)
                .with(SummaryEntitySource.class);
    }
}
