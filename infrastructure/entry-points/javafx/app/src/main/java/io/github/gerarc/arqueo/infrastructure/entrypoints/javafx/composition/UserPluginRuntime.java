package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition;

import io.github.gerarc.arqueo.application.keybinding.utils.KeybindingRegistry;
import io.github.gerarc.arqueo.application.plugin.usecase.ListPluginsUseCase;
import io.github.gerarc.arqueo.application.plugin.usecase.RescanPluginsUseCase;
import io.github.gerarc.arqueo.application.plugin.usecase.SetPluginApprovalUseCase;
import io.github.gerarc.arqueo.application.shared.usecase.PluginKernel;
import io.github.gerarc.arqueo.domain.analytics.api.GetSummaryReportServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.GetYearOverviewServicePort;
import io.github.gerarc.arqueo.domain.coverage.api.ListYearsServicePort;
import io.github.gerarc.arqueo.domain.data.api.DeleteEntityServicePort;
import io.github.gerarc.arqueo.domain.data.api.DeletePluginRecordServicePort;
import io.github.gerarc.arqueo.domain.data.api.DescribeEntitiesServicePort;
import io.github.gerarc.arqueo.domain.data.api.ListPluginRecordsServicePort;
import io.github.gerarc.arqueo.domain.data.api.PutPluginRecordServicePort;
import io.github.gerarc.arqueo.domain.data.api.QueryEntitiesServicePort;
import io.github.gerarc.arqueo.domain.data.api.SaveEntitiesServicePort;
import io.github.gerarc.arqueo.domain.data.api.SaveEntityServicePort;
import io.github.gerarc.arqueo.domain.export.exception.ExportException;
import io.github.gerarc.arqueo.domain.export.model.TabularExport;
import io.github.gerarc.arqueo.domain.export.utils.constants.ExportExceptionConstants;
import io.github.gerarc.arqueo.domain.importing.model.ImporterInfo;
import io.github.gerarc.arqueo.domain.movement.api.QueryMovementsServicePort;
import io.github.gerarc.arqueo.domain.plugin.api.ListPluginsServicePort;
import io.github.gerarc.arqueo.domain.plugin.api.RescanPluginsServicePort;
import io.github.gerarc.arqueo.domain.plugin.api.SetPluginApprovalServicePort;
import io.github.gerarc.arqueo.domain.plugin.model.PluginNotice;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.event.adapter.EventBusAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.adapter.PluginApprovalCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.adapter.PluginHostAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.DevPluginFolder;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.ActionContributionHandler;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.EventContributionHandler;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.ExporterContributionHandler;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.ImporterContributionHandler;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.ParserContributionHandler;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.SettingsContributionHandler;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.StatusContributionHandler;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.ThemeContributionHandler;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.ViewContributionHandler;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.WidgetContributionHandler;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.contribution.model.ContributionHandler;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.utils.constants.PanelConstants;
import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.controller.DeleteDataController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.controller.QueryDataController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.controller.SaveAllDataController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.controller.SaveDataController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.data.utils.CallLimiter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.plugin.utils.PluginGateway;
import io.github.gerarc.arqueo.infrastructure.entrypoints.plugingateway.store.controller.PluginStoreController;
import io.github.gerarc.arqueo.pluginapi.domain.data.api.DeleteDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.data.api.QueryDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.data.api.SaveAllDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.data.api.SaveDataServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataQuery;
import io.github.gerarc.arqueo.pluginapi.domain.data.model.DataRows;
import io.github.gerarc.arqueo.pluginapi.domain.export.model.ExporterContribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.model.Contribution;
import io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants;
import io.github.gerarc.arqueo.pluginapi.domain.settings.model.BoundSettings;
import io.github.gerarc.arqueo.pluginapi.domain.status.model.BoundStatusItem;
import io.github.gerarc.arqueo.pluginapi.domain.store.api.PluginStoreServicePort;
import io.github.gerarc.arqueo.pluginapi.domain.theme.model.ThemeContribution;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.BoundWidget;
import io.github.gerarc.arqueo.pluginapi.infrastructure.entrypoints.javafx.view.model.ViewContribution;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import static io.github.gerarc.arqueo.pluginapi.domain.plugin.utils.constants.PluginApiConstants.SCOPE_DATA_PREFIX;

/**
 * The runtime of the user plugins: the plugin host, the handlers that take what plugins contribute to the system that
 * owns it, the ports plugins may call and the plugin manager use cases. It starts after the bundled plugins, on the
 * services of their kernel.
 */
final class UserPluginRuntime {

    private final Optional<Path> directory;
    private final PluginHostAdapter host;
    private final ParserContributionHandler parsers;
    private final ExporterContributionHandler exporters = new ExporterContributionHandler();
    private final ImporterContributionHandler importers = new ImporterContributionHandler();
    private final ActionContributionHandler actions;
    private final ViewContributionHandler views;
    private final WidgetContributionHandler widgets = new WidgetContributionHandler();
    private final ThemeContributionHandler themes = new ThemeContributionHandler();
    private final SettingsContributionHandler settings = new SettingsContributionHandler();
    private final StatusContributionHandler status = new StatusContributionHandler();
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();
    private List<ContributionHandler> handlers = List.of();
    private ListPluginsServicePort listPlugins;
    private SetPluginApprovalServicePort setApproval;
    private RescanPluginsServicePort rescan;
    private Function<DataQuery, DataRows> panelData;
    private Supplier<Set<Currency>> panelCurrencies;

    /** @param kernel the kernel of the bundled plugins, known only once it started */
    UserPluginRuntime(Path databaseFile, boolean externalPlugins, Optional<DevPluginFolder> devPlugin,
            KeybindingRegistry keybindings, Supplier<PluginKernel> kernel) {
        this.directory = devPlugin.isPresent() ? devPlugin.map(DevPluginFolder::pluginsDirectory)
                : externalPlugins ? Optional.of(databaseFile.toAbsolutePath().getParent().resolve("plugins"))
                : Optional.empty();
        this.host = new PluginHostAdapter(directory);
        this.parsers = new ParserContributionHandler(() -> ArqueoComposition.bundledParsers(kernel.get()));
        this.actions = new ActionContributionHandler(keybindings);
        this.views = new ViewContributionHandler(keybindings);
        this.devPlugin = devPlugin;
    }

    private final Optional<DevPluginFolder> devPlugin;

    ParserContributionHandler parsers() {
        return parsers;
    }

    ImporterContributionHandler importers() {
        return importers;
    }

    /** Offers the ports plugins may call, then loads the approved plugins and wires what they contribute. */
    void start(PluginKernel kernel, EventBusAdapter eventBus, Supplier<Set<Currency>> currencies) {
        // What a plugin can reach is the contract's read ports, served by the plugin gateway from the use cases.
        new PluginGateway(kernel.service(QueryMovementsServicePort.class), kernel.service(ListYearsServicePort.class),
                kernel.service(GetYearOverviewServicePort.class), kernel.service(GetSummaryReportServicePort.class))
                .ports().forEach(host::offer);
        DescribeEntitiesServicePort describeEntities = kernel.service(DescribeEntitiesServicePort.class);
        QueryEntitiesServicePort queryEntities = kernel.service(QueryEntitiesServicePort.class);
        this.panelData = new QueryDataController(describeEntities, queryEntities, PanelConstants.SCOPES)::query;
        this.panelCurrencies = currencies;
        // One limit of 600 queries a minute per plugin, however many ports it asks for.
        Map<String, CallLimiter> queryLimiters = new ConcurrentHashMap<>();
        host.offerScoped(QueryDataServicePort.class, SCOPE_DATA_PREFIX,
                (id, scopes) -> new QueryDataController(describeEntities, queryEntities, scopes,
                        queryLimiters.computeIfAbsent(id, key -> new CallLimiter(600))));
        // Writes go through the use cases that own the rules, are logged per plugin and can be undone per plugin.
        SaveEntityServicePort saveEntity = kernel.service(SaveEntityServicePort.class);
        DeleteEntityServicePort deleteEntity = kernel.service(DeleteEntityServicePort.class);
        // A batch bigger than the user's threshold waits for the user in Settings.
        SaveEntitiesServicePort saveEntities = kernel.service(SaveEntitiesServicePort.class);
        host.offerScoped(SaveDataServicePort.class, SCOPE_DATA_PREFIX,
                (id, scopes) -> new SaveDataController(saveEntity, id, scopes));
        host.offerScoped(DeleteDataServicePort.class, SCOPE_DATA_PREFIX,
                (id, scopes) -> new DeleteDataController(deleteEntity, id, scopes));
        host.offerScoped(SaveAllDataServicePort.class, SCOPE_DATA_PREFIX,
                (id, scopes) -> new SaveAllDataController(saveEntities, id, scopes));
        // The data a plugin keeps for itself, in its own collections of the database.
        var putRecord = kernel.service(PutPluginRecordServicePort.class);
        var listRecords = kernel.service(ListPluginRecordsServicePort.class);
        var deleteRecord = kernel.service(DeletePluginRecordServicePort.class);
        host.offerScoped(PluginStoreServicePort.class, PluginApiConstants.SCOPE_STORE_PREFIX,
                (id, scopes) -> new PluginStoreController(putRecord, listRecords, deleteRecord, id, scopes));
        // Each kind of contribution has its own handler; a new kind is one more handler in this list.
        this.handlers = List.of(parsers, actions, views, widgets, settings, status, themes, exporters, importers,
                new EventContributionHandler(eventBus));
        // Every time a plugin starts or stops, what it contributes is taken again, then the window is told.
        host.addListener(this::changed);
        host.load(handlers.stream().collect(Collectors.toMap(ContributionHandler::kind, ContributionHandler::reservedIds)));
        this.listPlugins = new ListPluginsUseCase(host);
        this.setApproval = new SetPluginApprovalUseCase(host, new PluginApprovalCommandAdapter(directory), host);
        RescanPluginsServicePort realRescan = new RescanPluginsUseCase(host, host);
        // In development mode "Look again" first copies the plugin folder again, so a rebuild is picked up.
        this.rescan = devPlugin.isPresent() ? () -> {
            devPlugin.get().sync();
            return realRescan.rescanPlugins();
        } : realRescan;
    }

    private synchronized void changed() {
        List<Contribution> contributions = host.contributions();
        for (ContributionHandler handler : handlers) {
            handler.apply(contributions.stream().filter(contribution -> contribution.kind().equals(handler.kind()))
                    .toList());
        }
        listeners.forEach(Runnable::run);
    }

    void addListener(Runnable listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    void onNotice(Consumer<PluginNotice> sink) {
        host.onNotice(sink);
    }

    Optional<Path> directory() {
        return directory;
    }

    ListPluginsServicePort listPlugins() {
        return listPlugins;
    }

    SetPluginApprovalServicePort setApproval() {
        return setApproval;
    }

    RescanPluginsServicePort rescan() {
        return rescan;
    }

    List<ViewContribution> views() {
        return views.views();
    }

    List<BoundWidget> widgets() {
        return widgets.widgets();
    }

    List<BoundSettings> settingsSections() {
        return settings.sections();
    }

    List<BoundStatusItem> statusItems() {
        return status.items();
    }

    List<ThemeContribution> themes() {
        return themes.themes();
    }

    Map<String, Runnable> actionHandlers() {
        return actions.handlers();
    }

    List<ExporterContribution> exporterList() {
        return exporters.exporters();
    }

    List<ImporterInfo> importerList() {
        return importers.importers().stream()
                .map(importer -> new ImporterInfo(importer.id(), importer.label(), importer.extension())).toList();
    }

    Function<DataQuery, DataRows> panelData() {
        return panelData;
    }

    /** The currency "My panel" shows: the preferred one when an account uses it, else the first by code. */
    Currency panelCurrency() {
        Set<Currency> all = panelCurrencies.get();
        return all.stream().filter(currency -> currency.getCurrencyCode().equals(PanelConstants.PREFERRED_CURRENCY))
                .findFirst().orElseGet(() -> all.stream().min(Comparator.comparing(Currency::getCurrencyCode))
                        .orElse(Currency.getInstance(PanelConstants.PREFERRED_CURRENCY)));
    }

    /** The plugin exporter for the file name of the target, when a plugin contributed one for its extension. */
    Optional<ExporterContribution> exporterFor(Path target) {
        return exporters.forFile(target.getFileName().toString());
    }

    /** Writes the table with a plugin exporter. */
    static void write(ExporterContribution exporter, Path target, TabularExport table) {
        try (OutputStream out = Files.newOutputStream(target)) {
            exporter.writer().write(table.headers(), table.rows(), out);
        } catch (IOException | RuntimeException e) {
            throw new ExportException(ExportExceptionConstants.WRITE_FAILED, e);
        }
    }
}
