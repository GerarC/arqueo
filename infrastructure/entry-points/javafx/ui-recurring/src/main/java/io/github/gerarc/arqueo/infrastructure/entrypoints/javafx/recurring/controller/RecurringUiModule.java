package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.controller;

import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import io.github.gerarc.arqueo.domain.analytics.api.GetRecurringReportServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.mapper.RecurringMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.presenter.GetRecurringReportPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiScope;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModule;

import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.utils.constants.RecurringUiModuleConstants.VIEW;

/** The recurring view of one window. */
public final class RecurringUiModule implements UiModule {

    private final UiContext ui;
    private final RecurringController view;

    public RecurringUiModule(GetRecurringReportServicePort report, UiContext ui) {
        this.ui = ui;
        this.view = new RecurringController(ui.messages(), ui.formats(), new RecurringMapper(ui.messages(), ui.formats(), ui.categoryNames()),
                new GetRecurringReportPresenter(report, ui.background(), ui.ui()), ui.host()::showAll, (payment, kind) -> ui.host().drillDownSeries(payment.description(), payment.categoryId(), kind));
    }

    @Override
    public List<UiViewSlot> views() {
        return List.of(new UiViewSlot(VIEW, ui.messages().get("view.mode.recurring"), Icon.RECURRING, 30, view::root));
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
