package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.presenter.SetPluginApprovalPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.presenter.PendingPluginWritesPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.presenter.ImportPluginFilePresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.presenter.RescanPluginsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.presenter.ChangeKeybindingsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.presenter.ListKeybindingsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.presenter.ListPluginsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.presenter.ListPluginChangesPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.presenter.UndoPluginChangesPresenter;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.presenter.LinkPreviousAccountPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.presenter.UpdateAccountAliasPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModuleFactory;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.presenter.GetBalanceHistoryPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.presenter.KeybindingPresenters;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.presenter.PluginPresenters;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.ShellServices;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.ViewActionRegistrar;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.presenter.GetAccountDocumentsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.presenter.ListAvailableCurrenciesPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.presenter.ImportStatementsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.presenter.GetMovementDetailPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.presenter.ExportMovementsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.presenter.QueryMovementsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.presenter.ListYearsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.presenter.GetYearOverviewPresenter;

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
        ListAvailableCurrenciesPresenter currencies,
        GetMovementDetailPresenter movementDetail,
        ExportMovementsPresenter exportMovements,
        PluginPresenters plugins,
        KeybindingPresenters keybindings,
        List<UiModuleFactory> uiModules,
        ViewActionRegistrar registerViewAction,
        Executor background,
        Executor ui) {

    static Presenters create(ShellServices composition, Executor background, Executor ui) {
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
                new ListAvailableCurrenciesPresenter(composition.listYears(), composition.yearOverview(), background, ui),
                new GetMovementDetailPresenter(composition.movementDetail(), background, ui),
                new ExportMovementsPresenter(composition.listAllMovements(), composition.exportTable(), background,
                        ui),
                pluginPresenters(composition, background, ui),
                keybindingPresenters(composition, background, ui),
                composition.uiModules(), composition::registerViewAction, background, ui);
    }

    private static PluginPresenters pluginPresenters(ShellServices composition, Executor background, Executor ui) {
        return new PluginPresenters(
                new ListPluginsPresenter(composition.listPlugins(), background, ui),
                new SetPluginApprovalPresenter(composition.setPluginApproval(), background, ui),
                new RescanPluginsPresenter(composition.rescanPlugins(), background, ui),
                new UndoPluginChangesPresenter(composition.undoActorChanges(), background, ui),
                new ImportPluginFilePresenter(composition.importFile(), background, ui),
                composition::pluginImporters, composition::pluginExporters,
                composition::onPluginNotice, composition.pluginDirectory(), composition::pluginViews, composition::addPluginListener,
                composition.notifyViewOpened()::notifyViewOpened,
                new ListPluginChangesPresenter(composition.listChanges(), background, ui),
                new PendingPluginWritesPresenter(composition.listPendingWrites(), composition.confirmPendingWrite(),
                        background, ui),
                composition::onPendingWritesChange, composition.bulkWritePreference()::threshold,
                composition.bulkWritePreference()::save, composition::pluginSettingsSections,
                composition::pluginStatusItems,
                new io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.presenter.PanelPresenter(composition::pluginWidgets, composition.panelData(),
                        composition::panelCurrency));
    }

    private static KeybindingPresenters keybindingPresenters(ShellServices composition, Executor background, Executor ui) {
        return new KeybindingPresenters(
                new ListKeybindingsPresenter(composition.listKeybindings(), background, ui),
                new ChangeKeybindingsPresenter(composition.setKeybinding(), composition.resetKeybindings(),
                        background, ui),
                composition.pluginActionHandlers());
    }
}
