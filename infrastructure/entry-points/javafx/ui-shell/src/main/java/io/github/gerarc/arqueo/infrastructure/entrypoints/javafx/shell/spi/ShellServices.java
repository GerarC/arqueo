package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi;

import io.github.gerarc.arqueo.domain.account.api.LinkPreviousAccountServicePort;
import io.github.gerarc.arqueo.domain.account.api.UpdateAccountAliasServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.GetYearOverviewServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.ListYearsServicePort;
import io.github.gerarc.arqueo.domain.data.api.ConfirmPendingWriteServicePort;
import io.github.gerarc.arqueo.domain.data.api.ListChangesServicePort;
import io.github.gerarc.arqueo.domain.data.api.ListPendingWritesServicePort;
import io.github.gerarc.arqueo.domain.data.api.UndoActorChangesServicePort;
import io.github.gerarc.arqueo.domain.export.api.ExportTableServicePort;
import io.github.gerarc.arqueo.domain.importing.api.ImportFileServicePort;
import io.github.gerarc.arqueo.domain.importing.api.ImportStatementsServicePort;
import io.github.gerarc.arqueo.domain.keybinding.api.ListKeybindingsServicePort;
import io.github.gerarc.arqueo.domain.keybinding.api.ResetKeybindingsServicePort;
import io.github.gerarc.arqueo.domain.keybinding.api.SetKeybindingServicePort;
import io.github.gerarc.arqueo.domain.movement.api.GetBalanceHistoryServicePort;
import io.github.gerarc.arqueo.domain.movement.api.GetMovementDetailServicePort;
import io.github.gerarc.arqueo.domain.movement.api.ListAllMovementsServicePort;
import io.github.gerarc.arqueo.domain.movement.api.QueryMovementsServicePort;
import io.github.gerarc.arqueo.domain.plugin.api.ListPluginsServicePort;
import io.github.gerarc.arqueo.domain.plugin.api.NotifyViewOpenedServicePort;
import io.github.gerarc.arqueo.domain.plugin.api.RescanPluginsServicePort;
import io.github.gerarc.arqueo.domain.plugin.api.SetPluginApprovalServicePort;
import io.github.gerarc.arqueo.pluginapi.infrastructure.entrypoints.javafx.view.model.ViewContribution;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** What the window frame asks of the program that hosts it: use cases, plugin-runtime views and lifecycle announcements. */
public interface ShellServices {

    /** Registers (or renames) the shortcut action that shows a view; see {@link ViewActionRegistrar}. */
    void registerViewAction(String actionId, String title, int position);

    void addPluginListener(Runnable listener);

    void announceClosing();

    void announceStarted();

    GetBalanceHistoryServicePort balanceHistory();

    io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.BulkWritePreference bulkWritePreference();

    ConfirmPendingWriteServicePort confirmPendingWrite();

    ExportTableServicePort exportTable();

    io.github.gerarc.arqueo.domain.importing.api.ImportFileServicePort importFile();

    ImportStatementsServicePort importStatements();

    LinkPreviousAccountServicePort linkPreviousAccount();

    ListAllMovementsServicePort listAllMovements();

    ListChangesServicePort listChanges();

    ListKeybindingsServicePort listKeybindings();

    ListPendingWritesServicePort listPendingWrites();

    ListPluginsServicePort listPlugins();

    ListYearsServicePort listYears();

    GetMovementDetailServicePort movementDetail();

    io.github.gerarc.arqueo.domain.plugin.api.NotifyViewOpenedServicePort notifyViewOpened();

    void onPendingWritesChange(Runnable listener);

    void onPluginNotice(java.util.function.Consumer<io.github.gerarc.arqueo.domain.plugin.model.PluginNotice> sink);

    java.util.Currency panelCurrency();

    java.util.function.Function<io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery, io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows> panelData();

    Map<String, Runnable> pluginActionHandlers();

    Optional<Path> pluginDirectory();

    List<io.github.gerarc.arqueo.pluginapi.domain.settings.model.BoundSettings> pluginSettingsSections();

    List<ViewContribution> pluginViews();

    List<io.github.gerarc.arqueo.pluginapi.domain.widget.model.BoundWidget> pluginWidgets();

    QueryMovementsServicePort queryMovements();

    RescanPluginsServicePort rescanPlugins();

    ResetKeybindingsServicePort resetKeybindings();

    SetKeybindingServicePort setKeybinding();

    SetPluginApprovalServicePort setPluginApproval();

    java.util.List<io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModuleFactory> uiModules();

    UndoActorChangesServicePort undoActorChanges();

    UpdateAccountAliasServicePort updateAccountAlias();

    GetYearOverviewServicePort yearOverview();

    List<io.github.gerarc.arqueo.pluginapi.domain.status.model.BoundStatusItem> pluginStatusItems();

    List<io.github.gerarc.arqueo.pluginapi.domain.export.model.ExporterContribution> pluginExporters();

    List<io.github.gerarc.arqueo.domain.importing.model.ImporterInfo> pluginImporters();
}
