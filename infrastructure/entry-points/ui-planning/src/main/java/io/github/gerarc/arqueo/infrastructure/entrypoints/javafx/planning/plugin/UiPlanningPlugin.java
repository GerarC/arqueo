package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.plugin;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.controller.PlanningUiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiExtensionPoints;
import io.github.gerarc.arqueo.domain.classification.api.ListCategoriesServicePort;
import io.github.gerarc.arqueo.domain.planning.api.DeleteBudgetServicePort;
import io.github.gerarc.arqueo.domain.planning.api.GetFlowDiagramServicePort;
import io.github.gerarc.arqueo.domain.planning.api.GetPeriodComparisonServicePort;
import io.github.gerarc.arqueo.domain.planning.api.ListBudgetProgressServicePort;
import io.github.gerarc.arqueo.domain.planning.api.SaveBudgetServicePort;
import io.github.gerarc.arqueo.domain.shared.api.PluginContext;
import io.github.gerarc.arqueo.domain.shared.model.PluginDescriptor;
import io.github.gerarc.arqueo.domain.shared.spi.Plugin;

/** UI plugin "ui-planning": the period comparison, the budgets and the flow diagram. */
public final class UiPlanningPlugin implements Plugin {

    @Override
    public PluginDescriptor descriptor() {
        return PluginDescriptor.system("ui-planning", "1", "Planning views").requiring("planning", "classification");
    }

    @Override
    public void start(PluginContext context) {
        GetPeriodComparisonServicePort comparison = context.service(GetPeriodComparisonServicePort.class);
        GetFlowDiagramServicePort flow = context.service(GetFlowDiagramServicePort.class);
        ListBudgetProgressServicePort progress = context.service(ListBudgetProgressServicePort.class);
        SaveBudgetServicePort save = context.service(SaveBudgetServicePort.class);
        DeleteBudgetServicePort delete = context.service(DeleteBudgetServicePort.class);
        ListCategoriesServicePort categories = context.service(ListCategoriesServicePort.class);
        context.contribute(UiExtensionPoints.MODULE, ui -> new PlanningUiModule(comparison, flow, progress, save, delete, categories, ui));
    }
}
