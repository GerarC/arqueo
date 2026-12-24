package io.github.gerarc.arqueo.application.planning.plugin;

import io.github.gerarc.arqueo.application.planning.usecase.DeleteBudgetUseCase;
import io.github.gerarc.arqueo.application.planning.usecase.GetFlowDiagramUseCase;
import io.github.gerarc.arqueo.application.planning.usecase.GetPeriodComparisonUseCase;
import io.github.gerarc.arqueo.application.planning.usecase.ListBudgetProgressUseCase;
import io.github.gerarc.arqueo.application.planning.usecase.SaveBudgetUseCase;
import io.github.gerarc.arqueo.application.planning.extension.BudgetEntitySource;
import io.github.gerarc.arqueo.domain.planning.api.DeleteBudgetServicePort;
import io.github.gerarc.arqueo.domain.planning.api.GetFlowDiagramServicePort;
import io.github.gerarc.arqueo.domain.planning.api.GetPeriodComparisonServicePort;
import io.github.gerarc.arqueo.domain.planning.api.ListBudgetProgressServicePort;
import io.github.gerarc.arqueo.domain.planning.api.SaveBudgetServicePort;
import io.github.gerarc.arqueo.domain.shared.api.Registry;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataExtensionPoints.ENTITY_SOURCE;

/** System plugin "planning": builds the use cases of the feature and offers them as services. */
public final class PlanningPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("planning", "1", "Planning");
    }

    @Override
    public void configure(Registry registry) {
        registry.provide(ListBudgetProgressServicePort.class)
                .with(ListBudgetProgressUseCase.class);
        registry.provide(SaveBudgetServicePort.class)
                .with(SaveBudgetUseCase.class);
        registry.provide(DeleteBudgetServicePort.class)
                .with(DeleteBudgetUseCase.class);
        registry.provide(GetPeriodComparisonServicePort.class)
                .with(GetPeriodComparisonUseCase.class);
        registry.provide(GetFlowDiagramServicePort.class)
                .with(GetFlowDiagramUseCase.class);
        registry.contribute(ENTITY_SOURCE)
                .with(BudgetEntitySource.class);
    }
}
