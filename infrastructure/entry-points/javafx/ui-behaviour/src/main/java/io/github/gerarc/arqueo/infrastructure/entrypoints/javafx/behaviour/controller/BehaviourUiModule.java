package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.controller;

import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.controller.component.SmallSpendingPanel;
import io.github.gerarc.arqueo.domain.analytics.api.GetSmallSpendingServicePort;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import io.github.gerarc.arqueo.domain.analytics.api.GetBehaviourReportServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.mapper.BehaviourMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.presenter.GetBehaviourReportPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiScope;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModule;

import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.utils.constants.BehaviourUiModuleConstants.VIEW;

/** The behaviour view of one window. */
public final class BehaviourUiModule implements UiModule {

    private final UiContext ui;
    private final BehaviourController view;

    public BehaviourUiModule(GetBehaviourReportServicePort report, GetSmallSpendingServicePort smallSpending,
            UiContext ui) {
        this.ui = ui;
        this.view = new BehaviourController(ui.messages(), ui.formats(), new BehaviourMapper(ui.messages(), ui.formats()),
                new GetBehaviourReportPresenter(report, ui.background(), ui.ui()),
                new SmallSpendingPanel(ui, smallSpending),
                day -> ui.host().drillDownDates(new DateRange(day, day)),
                () -> ui.host().drillDown(FlowKind.EXPENSE));
    }

    @Override
    public List<UiViewSlot> views() {
        return List.of(new UiViewSlot(VIEW, ui.messages().get("view.mode.behaviour"), Icon.BEHAVIOUR, 20, view::root));
    }

    @Override
    public void start() {
        view.start();
    }

    /** Reads on every change of the scope, so the answer is ready when the user opens the view. */
    @Override
    public boolean eager() {
        return true;
    }

    @Override
    public void load(UiScope scope) {
        view.load(scope.currency(), scope.range(), scope.accounts());
    }
}
