package io.github.gerarc.arqueo.application.planning.plugin;

import io.github.gerarc.arqueo.application.planning.usecase.DeleteBudgetUseCase;
import io.github.gerarc.arqueo.application.planning.usecase.GetFlowDiagramUseCase;
import io.github.gerarc.arqueo.application.planning.usecase.GetPeriodComparisonUseCase;
import io.github.gerarc.arqueo.application.planning.usecase.ListBudgetProgressUseCase;
import io.github.gerarc.arqueo.application.planning.usecase.SaveBudgetUseCase;
import io.github.gerarc.arqueo.application.planning.utils.BudgetEntitySource;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.classification.spi.CategoryQueryPort;
import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import io.github.gerarc.arqueo.domain.coverage.model.AccountCoverage;
import io.github.gerarc.arqueo.domain.planning.api.DeleteBudgetServicePort;
import io.github.gerarc.arqueo.domain.planning.api.GetFlowDiagramServicePort;
import io.github.gerarc.arqueo.domain.planning.api.GetPeriodComparisonServicePort;
import io.github.gerarc.arqueo.domain.planning.api.ListBudgetProgressServicePort;
import io.github.gerarc.arqueo.domain.planning.api.SaveBudgetServicePort;
import io.github.gerarc.arqueo.domain.planning.spi.BudgetCommandPort;
import io.github.gerarc.arqueo.domain.planning.spi.BudgetQueryPort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.kernelapi.plugin.api.PluginContext;
import io.github.gerarc.arqueo.kernelapi.plugin.model.PluginDescriptor;
import io.github.gerarc.arqueo.kernelapi.plugin.spi.Plugin;
import java.util.Currency;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_SOURCE;

/** System plugin "planning": builds the use cases of the feature and offers them as services. */
public final class PlanningPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("planning", "1", "Planning").requiring("coverage", "persistence");
    }

    @Override
    public void start(PluginContext context) {
        GetCoverageReportServicePort getCoverageReportServicePort = context.service(GetCoverageReportServicePort.class);
        Supplier<Set<Currency>> currencies = () -> getCoverageReportServicePort.getCoverageReport().accounts().stream()
                .map(AccountCoverage::currency).collect(Collectors.toSet());
        BudgetQueryPort budgetQueryPort = context.service(BudgetQueryPort.class);
        AnalyticsQueryPort analyticsQueryPort = context.service(AnalyticsQueryPort.class);
        ListBudgetProgressServicePort listBudgetProgressServicePort = new ListBudgetProgressUseCase(budgetQueryPort, analyticsQueryPort);
        context.provide(ListBudgetProgressServicePort.class, listBudgetProgressServicePort);
        BudgetCommandPort budgetCommandPort = context.service(BudgetCommandPort.class);
        CategoryQueryPort categoryQueryPort = context.service(CategoryQueryPort.class);
        ClockPort clockPort = context.service(ClockPort.class);
        SaveBudgetServicePort saveBudgetServicePort = new SaveBudgetUseCase(budgetCommandPort, categoryQueryPort, clockPort);
        context.provide(SaveBudgetServicePort.class, saveBudgetServicePort);
        DeleteBudgetServicePort deleteBudgetServicePort = new DeleteBudgetUseCase(budgetCommandPort, clockPort);
        context.provide(DeleteBudgetServicePort.class, deleteBudgetServicePort);
        GetPeriodComparisonServicePort getPeriodComparisonServicePort = new GetPeriodComparisonUseCase(analyticsQueryPort);
        context.provide(GetPeriodComparisonServicePort.class, getPeriodComparisonServicePort);
        GetFlowDiagramServicePort getFlowDiagramServicePort = new GetFlowDiagramUseCase(analyticsQueryPort);
        context.provide(GetFlowDiagramServicePort.class, getFlowDiagramServicePort);
        context.contribute(ENTITY_SOURCE, new BudgetEntitySource(listBudgetProgressServicePort, currencies, clockPort));
    }
}
