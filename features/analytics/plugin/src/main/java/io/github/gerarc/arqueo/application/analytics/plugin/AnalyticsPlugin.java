package io.github.gerarc.arqueo.application.analytics.plugin;

import io.github.gerarc.arqueo.application.analytics.usecase.GetBankCostReportUseCase;
import io.github.gerarc.arqueo.application.analytics.usecase.GetCardReportUseCase;
import io.github.gerarc.arqueo.domain.analytics.api.GetBankCostReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.api.GetCardReportServicePort;
import io.github.gerarc.arqueo.application.analytics.usecase.GetBehaviourReportUseCase;
import io.github.gerarc.arqueo.application.analytics.usecase.GetRecurringReportUseCase;
import io.github.gerarc.arqueo.application.analytics.usecase.GetSummaryReportUseCase;
import io.github.gerarc.arqueo.application.analytics.utils.SummaryEntitySource;
import io.github.gerarc.arqueo.domain.analytics.api.GetBehaviourReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.api.GetRecurringReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.api.GetSummaryReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import io.github.gerarc.arqueo.domain.coverage.model.AccountCoverage;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;
import java.util.Currency;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_SOURCE;

/** System plugin "analytics": builds the use cases of the feature and offers them as services. */
public final class AnalyticsPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("analytics", "1", "Analytics").requiring("coverage", "persistence");
    }

    @Override
    public void start(PluginContext context) {
        GetCoverageReportServicePort getCoverageReportServicePort = context.service(GetCoverageReportServicePort.class);
        Supplier<Set<Currency>> currencies = () -> getCoverageReportServicePort.getCoverageReport().accounts().stream()
                .map(AccountCoverage::currency).collect(Collectors.toSet());
        AnalyticsQueryPort analyticsQueryPort = context.service(AnalyticsQueryPort.class);
        GetSummaryReportServicePort getSummaryReportServicePort = new GetSummaryReportUseCase(analyticsQueryPort);
        context.provide(GetSummaryReportServicePort.class, getSummaryReportServicePort);
        GetBehaviourReportServicePort getBehaviourReportServicePort = new GetBehaviourReportUseCase(analyticsQueryPort);
        context.provide(GetBehaviourReportServicePort.class, getBehaviourReportServicePort);
        StatementQueryPort statementQueryPort = context.service(StatementQueryPort.class);
        GetRecurringReportServicePort getRecurringReportServicePort = new GetRecurringReportUseCase(analyticsQueryPort, statementQueryPort);
        context.provide(GetRecurringReportServicePort.class, getRecurringReportServicePort);
        context.provide(GetCardReportServicePort.class, new GetCardReportUseCase(statementQueryPort));
        context.provide(GetBankCostReportServicePort.class,
                new GetBankCostReportUseCase(analyticsQueryPort, statementQueryPort));
        context.contribute(ENTITY_SOURCE, new SummaryEntitySource(getSummaryReportServicePort, currencies));
    }
}
