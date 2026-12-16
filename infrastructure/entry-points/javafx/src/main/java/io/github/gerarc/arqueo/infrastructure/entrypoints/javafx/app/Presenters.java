package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.presenter.LinkPreviousAccountPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.presenter.UpdateAccountAliasPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModuleFactory;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.presenter.GetBalanceHistoryPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.presenter.GetBehaviourReportPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.presenter.ClassificationPresenters;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.presenter.KeybindingPresenters;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.presenter.PluginPresenters;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.ArqueoComposition;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.presenter.GetAccountDocumentsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.presenter.ListAvailableCurrenciesPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.presenter.ImportStatementsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.presenter.GetMovementDetailPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.presenter.ExportMovementsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.presenter.QueryMovementsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.presenter.ListYearsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.presenter.GetYearOverviewPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.presenter.DeleteBudgetPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.presenter.GetFlowDiagramPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.presenter.GetPeriodComparisonPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.presenter.ListBudgetProgressPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.presenter.SaveBudgetPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.presenter.GetFinancialProfilePresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.presenter.GetRecurringReportPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.presenter.GetSummaryReportPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.presenter.TaxPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.presenter.DetectInternalTransfersPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.presenter.ListInternalTransfersPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.presenter.RemoveInternalTransferPresenter;

import java.util.List;
import java.util.concurrent.Executor;

/**
 * The presenters of the window. They outlive the window: a language change builds a new window that attaches to
 * the same presenters, which show their last answers and filters again.
 */
record Presenters(
        ListYearsPresenter listYears,
        GetYearOverviewPresenter yearOverview,
        QueryMovementsPresenter combinedMovements,
        QueryMovementsPresenter accountMovements,
        GetBalanceHistoryPresenter balance,
        GetAccountDocumentsPresenter documents,
        UpdateAccountAliasPresenter alias,
        LinkPreviousAccountPresenter link,
        ImportStatementsPresenter importing,
        ListInternalTransfersPresenter transfersList,
        DetectInternalTransfersPresenter transfersDetect,
        RemoveInternalTransferPresenter transfersRemove,
        ListAvailableCurrenciesPresenter currencies,
        GetSummaryReportPresenter summary,
        GetBehaviourReportPresenter behaviour,
        GetFinancialProfilePresenter profile,
        GetPeriodComparisonPresenter planningComparison,
        GetFlowDiagramPresenter flowDiagram,
        ListBudgetProgressPresenter budgetProgress,
        SaveBudgetPresenter saveBudget,
        DeleteBudgetPresenter deleteBudget,
        GetRecurringReportPresenter recurring,
        GetMovementDetailPresenter movementDetail,
        ExportMovementsPresenter exportMovements,
        ClassificationPresenters classification,
        PluginPresenters plugins,
        KeybindingPresenters keybindings,
        TaxPresenter tax,
        List<UiModuleFactory> uiModules,
        Executor background,
        Executor ui) {

    static Presenters create(ArqueoComposition composition, Executor background, Executor ui) {
        return new Presenters(
                new ListYearsPresenter(composition.listYears(), background, ui),
                new GetYearOverviewPresenter(composition.yearOverview(), background, ui),
                new QueryMovementsPresenter(composition.queryMovements(), background, ui),
                new QueryMovementsPresenter(composition.queryMovements(), background, ui),
                new GetBalanceHistoryPresenter(composition.balanceHistory(), background, ui),
                new GetAccountDocumentsPresenter(composition.yearOverview(), background, ui),
                new UpdateAccountAliasPresenter(composition.updateAccountAlias(), background, ui),
                new LinkPreviousAccountPresenter(composition.linkPreviousAccount(), background, ui),
                new ImportStatementsPresenter(composition.importStatements(), background, ui),
                new ListInternalTransfersPresenter(composition.listInternalTransfers(), background, ui),
                new DetectInternalTransfersPresenter(composition.detectInternalTransfers(), background, ui),
                new RemoveInternalTransferPresenter(composition.removeInternalTransfer(), background, ui),
                new ListAvailableCurrenciesPresenter(composition.listYears(), composition.yearOverview(), background, ui),
                new GetSummaryReportPresenter(composition.summaryReport(), background, ui),
                new GetBehaviourReportPresenter(composition.behaviourReport(), background, ui),
                new GetFinancialProfilePresenter(composition.financialProfile(), composition.listCategories(),
                        background, ui),
                new GetPeriodComparisonPresenter(composition.periodComparison(), composition.listCategories(),
                        background, ui),
                new GetFlowDiagramPresenter(composition.flowDiagram(), composition.listCategories(), background, ui),
                new ListBudgetProgressPresenter(composition.budgetProgress(), composition.listCategories(),
                        background, ui),
                new SaveBudgetPresenter(composition.saveBudget(), background, ui),
                new DeleteBudgetPresenter(composition.deleteBudget(), background, ui),
                new GetRecurringReportPresenter(composition.recurringReport(), background, ui),
                new GetMovementDetailPresenter(composition.movementDetail(), background, ui),
                new ExportMovementsPresenter(composition.listAllMovements(), composition.exportTable(), background,
                        ui),
                ClassificationPresenters.create(composition, background, ui),
                PluginPresenters.create(composition, background, ui),
                KeybindingPresenters.create(composition, background, ui),
                new TaxPresenter(composition.taxReport(), composition.setTaxParameter(),
                        composition.setTaxBrackets(), composition.loadSuggestedBrackets(), composition.setTrm(), composition.importIncomeCertificate(), composition.addTaxEntry(),
                        composition.updateTaxEntry(), composition.removeTaxEntry(), composition.exportTable(), composition.taxDirectory(), background,
                        ui),
                composition.uiModules(), background, ui);
    }
}
