package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.controller;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiViewIds;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.analytics.api.GetBankCostReportServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.presenter.GetBankCostReportPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.mapper.BankCostMapper;
import java.util.Optional;
import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import io.github.gerarc.arqueo.domain.profile.api.GetFinancialProfileServicePort;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import io.github.gerarc.arqueo.domain.analytics.api.GetSummaryReportServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiScope;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.mapper.SummaryMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.presenter.GetSummaryReportPresenter;

import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.utils.constants.SummaryUiModuleConstants.VIEW;

/** The summary view of one window; its clicks go to the window through the host. */
public final class SummaryUiModule implements UiModule {

    private final UiContext ui;
    private final SummaryController view;
    private final GetBankCostReportPresenter costs;

    public SummaryUiModule(GetSummaryReportServicePort report, GetFinancialProfileServicePort profile,
            GetBankCostReportServicePort costReport, GetCoverageReportServicePort coverage, UiContext ui) {
        this.ui = ui;
        this.view = new SummaryController(ui.messages(), ui.formats(),
                new SummaryMapper(ui.messages(), ui.formats(), ui.accountLabel()),
                new GetSummaryReportPresenter(report, profile, coverage, ui.background(), ui.ui()));
        this.costs = new GetBankCostReportPresenter(costReport, new BankCostMapper(ui.formats(),
                account -> ui.accountLabel().apply(account.id()).orElseGet(() -> ui.labels().account(account))),
                ui.background(), ui.ui());
        view.setOnMovementChosen(row -> ui.host().inspect(row.movementId(), row.accountId(), row.date()));
        view.setOnMonthChosen((month, kind) -> ui.host().drillDown(month, kind));
        view.setOnKindChosen(kind -> ui.host().drillDown(kind));
        view.setOnAccountsChosen(() -> ui.host().showView(UiViewIds.ACCOUNTS));
    }

    @Override
    public List<UiViewSlot> views() {
        return List.of(new UiViewSlot(VIEW, ui.messages().get("view.mode.summary"), Icon.SUMMARY, 10, view::root));
    }

    @Override
    public void start() {
        view.start();
        costs.attach(view);
    }

    /** Reads on every change of the scope, so the answer is ready when the user opens the view. */
    @Override
    public boolean eager() {
        return true;
    }

    @Override
    public void load(UiScope scope) {
        view.load(scope.currency(), scope.range(), scope.accounts());
        costs.load(scope.currency() == null || scope.range() == null ? Optional.empty()
                : Optional.of(new SummaryQuery(scope.currency(), scope.range(), scope.accounts())));
    }

    @Override
    public void refresh() {
        costs.refresh();
    }
}
