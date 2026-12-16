package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.workbench.presenter;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.presenter.LinkPreviousAccountPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.presenter.UpdateAccountAliasPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.presenter.GetBalanceHistoryPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.presenter.GetAccountDocumentsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.presenter.ListAvailableCurrenciesPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.presenter.GetMovementDetailPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.presenter.ExportMovementsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.presenter.QueryMovementsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.presenter.ListYearsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.presenter.GetYearOverviewPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.WorkbenchServices;

import java.util.concurrent.Executor;

/**
 * The presenters of the workbench. They outlive the window: a language change builds a new window that attaches to
 * the same presenters, which show their last answers and filters again.
 */
public record WorkbenchPresenters(
        ListYearsPresenter listYears,
        GetYearOverviewPresenter yearOverview,
        QueryMovementsPresenter combinedMovements,
        QueryMovementsPresenter accountMovements,
        GetBalanceHistoryPresenter balance,
        GetAccountDocumentsPresenter documents,
        UpdateAccountAliasPresenter alias,
        LinkPreviousAccountPresenter link,
        ListAvailableCurrenciesPresenter currencies,
        GetMovementDetailPresenter movementDetail,
        ExportMovementsPresenter exportMovements) {

    public static WorkbenchPresenters create(WorkbenchServices composition, Executor background, Executor writer,
            Executor ui) {
        return new WorkbenchPresenters(
                new ListYearsPresenter(composition.listYears(), background, ui),
                new GetYearOverviewPresenter(composition.yearOverview(), background, ui),
                new QueryMovementsPresenter(composition.queryMovements(), background, ui),
                new QueryMovementsPresenter(composition.queryMovements(), background, ui),
                new GetBalanceHistoryPresenter(composition.balanceHistory(), background, ui),
                new GetAccountDocumentsPresenter(composition.yearOverview(), background, ui),
                new UpdateAccountAliasPresenter(composition.updateAccountAlias(), writer, ui),
                new LinkPreviousAccountPresenter(composition.linkPreviousAccount(), writer, ui),
                new ListAvailableCurrenciesPresenter(composition.listYears(), composition.yearOverview(), background, ui),
                new GetMovementDetailPresenter(composition.movementDetail(), background, ui),
                new ExportMovementsPresenter(composition.listAllMovements(), composition.exportTable(), background,
                        ui));
    }
}
