package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.controller;

import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import io.github.gerarc.arqueo.domain.classification.api.ListCategoriesServicePort;
import io.github.gerarc.arqueo.domain.planning.api.DeleteBudgetServicePort;
import io.github.gerarc.arqueo.domain.planning.api.GetFlowDiagramServicePort;
import io.github.gerarc.arqueo.domain.planning.api.GetPeriodComparisonServicePort;
import io.github.gerarc.arqueo.domain.planning.api.ListBudgetProgressServicePort;
import io.github.gerarc.arqueo.domain.planning.api.SaveBudgetServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.mapper.BudgetsMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.mapper.ComparisonMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.mapper.FlowMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.presenter.DeleteBudgetPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.presenter.GetFlowDiagramPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.presenter.GetPeriodComparisonPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.presenter.ListBudgetProgressPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.presenter.SaveBudgetPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiScope;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModule;

import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.utils.constants.PlanningUiModuleConstants.VIEW;

/** The planning view of one window: period comparison, budgets and flow diagram. */
public final class PlanningUiModule implements UiModule {

    private final UiContext ui;
    private final PlanningController view;

    public PlanningUiModule(GetPeriodComparisonServicePort comparison, GetFlowDiagramServicePort flow,
            ListBudgetProgressServicePort progress, SaveBudgetServicePort save, DeleteBudgetServicePort delete,
            ListCategoriesServicePort categories, UiContext ui) {
        this.ui = ui;
        MoneyFormat money = new MoneyFormat(ui.formats());
        this.view = new PlanningController(List.of(
                new ComparisonTab(ui.messages(), ui.formats(), new ComparisonMapper(ui.messages(), ui.formats()),
                        new GetPeriodComparisonPresenter(comparison, categories, ui.background(), ui.ui()),
                        (category, range) -> ui.host().drillDownCategory(category, range),
                        kind -> ui.host().drillDown(kind)),
                new BudgetsTab(ui.messages(), ui.formats(),
                        new BudgetsMapper(ui.messages(), ui.formats().formatLocale()),
                        new ListBudgetProgressPresenter(progress, categories, ui.background(), ui.ui()),
                        new SaveBudgetPresenter(save, ui.writer(), ui.ui()),
                        new DeleteBudgetPresenter(delete, ui.writer(), ui.ui()), ui.host()::owner,
                        (category, range) -> ui.host().drillDownCategory(category, range)),
                new FlowTab(ui.messages(), money, new FlowMapper(ui.messages(), money),
                        new GetFlowDiagramPresenter(flow, categories, ui.background(), ui.ui()))));
    }

    @Override
    public List<UiViewSlot> views() {
        return List.of(new UiViewSlot(VIEW, ui.messages().get("view.mode.planning"), Icon.PLANNING, 50, view::root));
    }

    @Override
    public void start() {
        view.start();
    }

    @Override
    public void load(UiScope scope) {
        view.load(scope.currency(), scope.range(), scope.accounts());
    }
}
