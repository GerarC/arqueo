package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition;

import io.github.gerarc.arqueo.domain.statement.api.ListStatementFormatsServicePort;
import io.github.gerarc.arqueo.application.statement.service.StatementParserRegistry;
import io.github.gerarc.arqueo.application.statement.service.impl.DefaultStatementParserRegistry;
import io.github.gerarc.arqueo.application.data.utils.PendingWrites;
import io.github.gerarc.arqueo.application.export.usecase.ExportTableUseCase;
import io.github.gerarc.arqueo.application.keybinding.utils.KeybindingRegistry;
import io.github.gerarc.arqueo.application.planning.service.BudgetWatch;
import io.github.gerarc.arqueo.application.planning.service.impl.BudgetExceededWatch;
import io.github.gerarc.arqueo.domain.statement.utils.constants.StatementExtensionPoints;
import io.github.gerarc.arqueo.application.shared.usecase.PluginKernel;
import io.github.gerarc.arqueo.domain.account.api.LinkPreviousAccountServicePort;
import io.github.gerarc.arqueo.domain.account.api.UpdateAccountAliasServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.GetYearOverviewServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.ListYearsServicePort;
import io.github.gerarc.arqueo.domain.data.api.ConfirmPendingWriteServicePort;
import io.github.gerarc.arqueo.domain.data.api.ListChangesServicePort;
import io.github.gerarc.arqueo.domain.data.api.ListPendingWritesServicePort;
import io.github.gerarc.arqueo.domain.data.api.UndoActorChangesServicePort;
import io.github.gerarc.arqueo.domain.data.spi.BulkWriteThresholdPort;
import io.github.gerarc.arqueo.domain.export.api.ExportTableServicePort;
import io.github.gerarc.arqueo.domain.export.spi.TableExportPort;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.importing.api.ImportFileServicePort;
import io.github.gerarc.arqueo.domain.importing.model.ImporterInfo;
import io.github.gerarc.arqueo.domain.importing.spi.StatementImporterSource;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParserSource;
import io.github.gerarc.arqueo.domain.keybinding.api.ListKeybindingsServicePort;
import io.github.gerarc.arqueo.domain.keybinding.api.ResetKeybindingsServicePort;
import io.github.gerarc.arqueo.domain.keybinding.api.SetKeybindingServicePort;
import io.github.gerarc.arqueo.domain.movement.api.GetBalanceHistoryServicePort;
import io.github.gerarc.arqueo.domain.movement.api.GetMovementDetailServicePort;
import io.github.gerarc.arqueo.domain.movement.api.ListAllMovementsServicePort;
import io.github.gerarc.arqueo.domain.movement.api.QueryMovementsServicePort;
import io.github.gerarc.arqueo.domain.planning.api.ListBudgetProgressServicePort;
import io.github.gerarc.arqueo.domain.plugin.api.ListPluginsServicePort;
import io.github.gerarc.arqueo.domain.plugin.api.NotifyViewOpenedServicePort;
import io.github.gerarc.arqueo.domain.plugin.api.RescanPluginsServicePort;
import io.github.gerarc.arqueo.domain.plugin.api.SetPluginApprovalServicePort;
import io.github.gerarc.arqueo.domain.plugin.model.PluginNotice;
import io.github.gerarc.arqueo.domain.shared.model.AppLifecycleEvent;
import io.github.gerarc.arqueo.domain.shared.model.DomainEvent;
import io.github.gerarc.arqueo.domain.shared.model.StorageLocation;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.event.adapter.EventBusAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.DevPluginFolder;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.BulkWritePreference;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.BuiltInActions;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.ShellServices;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModuleFactory;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UserPluginServices;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.WorkbenchServices;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiExtensionPoints;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows;
import io.github.gerarc.arqueo.pluginapi.domain.export.model.ExporterContribution;
import io.github.gerarc.arqueo.pluginapi.domain.settings.model.BoundSettings;
import io.github.gerarc.arqueo.pluginapi.domain.status.model.BoundStatusItem;
import io.github.gerarc.arqueo.pluginapi.domain.theme.model.ThemeContribution;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.BoundWidget;
import io.github.gerarc.arqueo.pluginapi.infrastructure.entrypoints.javafx.view.model.ViewContribution;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Builds the object graph of the application once: starts the kernel of the bundled plugins with the services only the
 * running program can build, starts the runtime of the user plugins on top of it, and answers the UI plugins what they
 * ask of the host. Every use case itself comes from a plugin of the kernel.
 */
public final class ArqueoComposition implements ShellServices {

    private final System.Logger log = System.getLogger(ArqueoComposition.class.getName());
    private final KeybindingRegistry keybindingRegistry = new KeybindingRegistry();
    private final PendingWrites pendingWrites = new PendingWrites();
    private final BulkWritePreference bulkWritePreference = new BulkWritePreference();
    /** The kernel the bundled (system) plugins run on. */
    private final PluginKernel kernel;
    private final UserPluginRuntime plugins;
    private final ExportTableServicePort exportTable;

    /**
     * Opens (and migrates) the database and wires the host.
     *
     * @param databaseFile SQLite file; created with its parent folders when absent
     * @param passwords    where PDF passwords come from
     */
    public ArqueoComposition(Path databaseFile, PdfPasswordProvider passwords) {
        this(databaseFile, passwords, false);
    }

    /**
     * Like the constructor without the flag; when {@code externalPlugins} is true the approved parser plugins found
     * in the {@code plugins} folder next to the database are loaded too.
     */
    public ArqueoComposition(Path databaseFile, PdfPasswordProvider passwords, boolean externalPlugins) {
        this(databaseFile, passwords, externalPlugins, Optional.empty());
    }

    /** @param devPlugin a plugin folder under development: it is the only plugin loaded, approved for this run */
    public ArqueoComposition(Path databaseFile, PdfPasswordProvider passwords, boolean externalPlugins,
            Optional<DevPluginFolder> devPlugin) {
        AtomicReference<PluginKernel> kernelHolder = new AtomicReference<>();
        AtomicReference<ExportTableServicePort> exportHolder = new AtomicReference<>();
        this.plugins = new UserPluginRuntime(databaseFile, externalPlugins, devPlugin, keybindingRegistry,
                kernelHolder::get);
        // The objects only this program can build; the bundled plugins ask for them like any other service.
        this.kernel = SystemKernel.start(new StorageLocation(databaseFile), host -> {
            host.provideHostService(PdfPasswordProvider.class, passwords);
            host.provideHostService(KeybindingRegistry.class, keybindingRegistry);
            host.provideHostService(ExportTableServicePort.class,
                    (target, table) -> exportHolder.get().exportTable(target, table));
            host.provideHostService(PendingWrites.class, pendingWrites);
            host.provideHostService(BulkWriteThresholdPort.class, bulkWritePreference::threshold);
            host.provideHostService(StatementParserSource.class, plugins.parsers()::parsers);
            host.provideHostService(StatementImporterSource.class, plugins.importers()::importers);
        });
        kernelHolder.set(kernel);
        BuiltInActions.all().forEach(keybindingRegistry::register);

        EventBusAdapter eventBus = new EventBusAdapter();
        // The currencies of the accounts that have documents: what the budget and summary datasets are split by.
        Supplier<Set<Currency>> currencies = () -> service(GetCoverageReportServicePort.class).getCoverageReport()
                .currencies();
        BudgetWatch budgetWatch = new BudgetExceededWatch(eventBus, service(ListBudgetProgressServicePort.class), currencies,
                ClockPort.system(), Executors.newSingleThreadExecutor(runnable -> {
                    Thread thread = new Thread(runnable, "arqueo-budget-watch");
                    thread.setDaemon(true);
                    return thread;
                }));
        // What is published on the kernel bus reaches the user plugins, then the budget watch, which adds
        // BudgetExceeded for them after the events that can change what was spent.
        kernel.subscribe(DomainEvent.class, eventBus::publish);
        kernel.subscribe(DomainEvent.class, budgetWatch::on);
        plugins.start(kernel, eventBus, currencies);

        TableExportPort tableExport = service(TableExportPort.class);
        this.exportTable = new ExportTableUseCase((target, table) -> {
            Optional<ExporterContribution> exporter = plugins.exporterFor(target);
            if (exporter.isPresent()) {
                UserPluginRuntime.write(exporter.get(), target, table);
            } else {
                tableExport.write(target, table);
            }
        });
        exportHolder.set(exportTable);
        log.log(System.Logger.Level.INFO, "Wiring done");
    }

    /** The parsers that come with the application. */
    public static StatementParserRegistry parserRegistry() {
        PluginKernel kernel = SystemKernel.startOnly("parsers-nu", "parsers-bancolombia", "parsers-accival");
        return new DefaultStatementParserRegistry(() -> bundledParsers(kernel));
    }

    /** The parsers the running system plugins contributed. */
    static List<StatementParser> bundledParsers(PluginKernel kernel) {
        return new ArrayList<>(kernel.contributions(StatementExtensionPoints.PARSER));
    }

    /** A use case or port a bundled plugin provides (the developer tools call the use cases through this). */
    public <T> T service(Class<T> type) {
        return kernel.service(type);
    }

    public void announceStarted() {
        kernel.publish(new AppLifecycleEvent(false));
    }

    @Override
    public void announceClosing() {
        kernel.publish(new AppLifecycleEvent(true));
        kernel.close();
    }

    @Override
    public void registerViewAction(String actionId, String title, int position) {
        keybindingRegistry.unregister(actionId);
        keybindingRegistry.register(BuiltInActions.viewAction(actionId, title, position));
    }

    @Override
    public ListStatementFormatsServicePort statementFormats() {
        return kernel.service(ListStatementFormatsServicePort.class);
    }

    @Override
    public List<UiModuleFactory> uiModules() {
        return kernel.contributions(UiExtensionPoints.MODULE);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T uiService(Class<T> type) {
        if (type == UserPluginServices.class || type == WorkbenchServices.class) {
            return (T) this;
        }
        throw new IllegalArgumentException("No UI service " + type.getName());
    }

    // ------------------------------------------------------------------------------- the workbench

    @Override
    public GetCoverageReportServicePort coverageReport() {
        return service(GetCoverageReportServicePort.class);
    }

    @Override
    public GetBalanceHistoryServicePort balanceHistory() {
        return service(GetBalanceHistoryServicePort.class);
    }

    @Override
    public ExportTableServicePort exportTable() {
        return exportTable;
    }

    @Override
    public LinkPreviousAccountServicePort linkPreviousAccount() {
        return service(LinkPreviousAccountServicePort.class);
    }

    @Override
    public ListAllMovementsServicePort listAllMovements() {
        return service(ListAllMovementsServicePort.class);
    }

    @Override
    public ListYearsServicePort listYears() {
        return service(ListYearsServicePort.class);
    }

    @Override
    public GetMovementDetailServicePort movementDetail() {
        return service(GetMovementDetailServicePort.class);
    }

    @Override
    public QueryMovementsServicePort queryMovements() {
        return service(QueryMovementsServicePort.class);
    }

    @Override
    public UpdateAccountAliasServicePort updateAccountAlias() {
        return service(UpdateAccountAliasServicePort.class);
    }

    @Override
    public GetYearOverviewServicePort yearOverview() {
        return service(GetYearOverviewServicePort.class);
    }

    // --------------------------------------------------------------- the user plugins and the shortcuts

    @Override
    public void addPluginListener(Runnable listener) {
        plugins.addListener(listener);
    }

    @Override
    public BulkWritePreference bulkWritePreference() {
        return bulkWritePreference;
    }

    @Override
    public ConfirmPendingWriteServicePort confirmPendingWrite() {
        return service(ConfirmPendingWriteServicePort.class);
    }

    @Override
    public ImportFileServicePort importFile() {
        return service(ImportFileServicePort.class);
    }

    @Override
    public ListChangesServicePort listChanges() {
        return service(ListChangesServicePort.class);
    }

    @Override
    public ListKeybindingsServicePort listKeybindings() {
        return service(ListKeybindingsServicePort.class);
    }

    @Override
    public ListPendingWritesServicePort listPendingWrites() {
        return service(ListPendingWritesServicePort.class);
    }

    @Override
    public ListPluginsServicePort listPlugins() {
        return plugins.listPlugins();
    }

    @Override
    public NotifyViewOpenedServicePort notifyViewOpened() {
        return service(NotifyViewOpenedServicePort.class);
    }

    @Override
    public void onPendingWritesChange(Runnable listener) {
        pendingWrites.onChange(listener);
    }

    @Override
    public void onPluginNotice(Consumer<PluginNotice> sink) {
        plugins.onNotice(sink);
    }

    @Override
    public Currency panelCurrency() {
        return plugins.panelCurrency();
    }

    @Override
    public Function<DataQuery, DataRows> panelData() {
        return plugins.panelData();
    }

    @Override
    public Map<String, Runnable> pluginActionHandlers() {
        return plugins.actionHandlers();
    }

    @Override
    public Optional<Path> pluginDirectory() {
        return plugins.directory();
    }

    @Override
    public List<BoundSettings> pluginSettingsSections() {
        return plugins.settingsSections();
    }

    @Override
    public List<ViewContribution> pluginViews() {
        return plugins.views();
    }

    @Override
    public List<BoundWidget> pluginWidgets() {
        return plugins.widgets();
    }

    @Override
    public RescanPluginsServicePort rescanPlugins() {
        return plugins.rescan();
    }

    @Override
    public ResetKeybindingsServicePort resetKeybindings() {
        return service(ResetKeybindingsServicePort.class);
    }

    @Override
    public SetKeybindingServicePort setKeybinding() {
        return service(SetKeybindingServicePort.class);
    }

    @Override
    public SetPluginApprovalServicePort setPluginApproval() {
        return plugins.setApproval();
    }

    @Override
    public UndoActorChangesServicePort undoActorChanges() {
        return service(UndoActorChangesServicePort.class);
    }

    @Override
    public List<BoundStatusItem> pluginStatusItems() {
        return plugins.statusItems();
    }

    @Override
    public List<ExporterContribution> pluginExporters() {
        return plugins.exporterList();
    }

    @Override
    public List<ImporterInfo> pluginImporters() {
        return plugins.importerList();
    }

    /** The themes user plugins contribute. */
    public List<ThemeContribution> pluginThemes() {
        return plugins.themes();
    }
}
