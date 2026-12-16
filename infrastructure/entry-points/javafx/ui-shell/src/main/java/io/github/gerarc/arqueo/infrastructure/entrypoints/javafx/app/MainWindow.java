package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import java.util.function.Supplier;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiSettingsSection;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiSettingsPage;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.movement.model.MovementDetailQuery;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller.AccountAliasController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller.AccountLinkController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller.AccountViewController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.mapper.AccountLabelMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.AccountRef;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.*;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.PluginViewHost;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.ViewPrinter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.controller.BalanceChartController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.mapper.BalanceMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.controller.DocumentsController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.mapper.DocumentsMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller.ActiveFiltersController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller.FilterPanelController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller.MovementFiltersController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.DashboardFilter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.MovementExtras;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.RangeKind;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.*;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.controller.MovementInspectorController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.mapper.MovementDetailMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.controller.MovementsController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.mapper.MovementExportMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.mapper.MovementRowMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.model.Result;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.presenter.QueryMovementsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel.MovementRowVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.controller.NavigationController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.mapper.NavigationMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.AccountNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.InstitutionNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.NavNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.YearNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.presenter.SelectionState;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavigationVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.controller.YearOverviewController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.mapper.YearOverviewMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.CategoryNames;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiMenuEntry;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiScope;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiTopBarItem;
import io.github.gerarc.arqueo.uikit.component.organism.model.Command;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiHost;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiViewIds;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.molecule.DropOverlay;
import io.github.gerarc.arqueo.uikit.component.molecule.ToastHost;
import io.github.gerarc.arqueo.uikit.component.organism.CommandPalette;
import io.github.gerarc.arqueo.uikit.component.template.AppShell;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.uikit.util.dnd.FileDrop;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import io.github.gerarc.arqueo.uikit.util.window.WindowChrome;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.nio.file.Path;
import java.time.Clock;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiActionIds.*;

/**
 * The one window of the application, built in code so every text goes through the message bundles: toolbar,
 * navigation tree, the centre for the selection (year overview or one account) and the results area. A language
 * change builds a new instance, which attaches to the same presenters and selection state.
 */
final class MainWindow implements UiHost {

    private final Messages messages;
    private final EnumLabels labels;
    private final SelectionState selection;
    private final Parent root;
    private final Presenters presenters;
    private final DashboardFilter filter;
    private final FilterPanelController filterPanel;
    private final MovementFiltersController movementFilters;
    private final PanelLayout panels = new PanelLayout();
    private final ViewSwitcher switcher;
    private final ViewScope scope;
    private final CrossFilter crossFilter;
    private final StackPane centerHost = new StackPane();
    private final NavigationController navigation;
    private final YearOverviewController yearView;
    private final AccountViewController accountView;
    private final MovementsController combinedMovements;
    private final MovementsController accountMovements;
    private final BalanceChartController balanceChart;
    private final DocumentsController documentsTab;
    private final AccountAliasController aliasDialog;
    private final AccountLinkController linkDialog;
    private final List<UiModule> uiModules;
    private final Map<String, UiViewSlot> uiViews = new HashMap<>();
    private final Map<String, UiModule> uiModuleOfView = new HashMap<>();
    private final Map<String, Runnable> uiActions = new HashMap<>();
    /** Holds the health pill; a tone change builds a new badge instead of restyling the old one. */
    private final StackPane healthPill = new StackPane();
    private final SupportedLanguage language;
    private final Consumer<SupportedLanguage> onLanguageChosen;
    /** The user plugin views come from the modules, so the menu always lists the running ones. */
    private final Supplier<List<PluginViewHost>> pluginViewHosts;
    private final ToastHost toasts = new ToastHost();
    private final CommandPalette palette;
    private PaletteCommands paletteCommands;
    private final MovementInspectorController inspector;
    private final ActiveFiltersController activeFilters;
    private CompletableFuture<Void> navigationRefresh;
    private NavNode restoreTarget;

    MainWindow(Messages messages, DisplayFormats formats, boolean demo, SupportedLanguage current,
            Consumer<SupportedLanguage> onLanguageChosen, Presenters presenters, SelectionState selection,
            DashboardFilter filter, Stage stage) {
        this.messages = messages;
        this.language = current;
        this.onLanguageChosen = onLanguageChosen;
        this.filter = filter;
        this.labels = new EnumLabels(messages);
        this.selection = selection;
        this.presenters = presenters;
        this.restoreTarget = selection.selected();

        CodeMessages codes = new CodeMessages(messages);
        AccountLabelMapper accountLabels = new AccountLabelMapper(messages, labels);
        CategoryNames categoryNames = new CategoryNames(messages);
        MovementRowMapper rowMapper = new MovementRowMapper(messages, formats, categoryNames::text);
        YearOverviewMapper overviewMapper = new YearOverviewMapper(messages, formats, labels, codes, accountLabels,
                Clock.systemDefaultZone());

        combinedMovements = new MovementsController(messages, formats, labels, rowMapper,
                presenters.combinedMovements(), true);
        accountMovements = new MovementsController(messages, formats, labels, rowMapper,
                presenters.accountMovements(), false);
        yearView = new YearOverviewController(messages, overviewMapper, presenters.yearOverview(),
                combinedMovements, selection, this::openAccount);
        aliasDialog = new AccountAliasController(messages, presenters.alias(), accountLabels,
                this::ownerWindow, this::aliasChanged);
        linkDialog = new AccountLinkController(messages, presenters.link(), this::allAccounts,
                this::ownerWindow, this::aliasChanged);
        balanceChart = new BalanceChartController(messages, formats, new BalanceMapper(messages, formats),
                presenters.balance());
        documentsTab = new DocumentsController(messages, new DocumentsMapper(messages, formats, labels),
                presenters.documents());
        accountView = new AccountViewController(messages, accountMovements, documentsTab, balanceChart, selection,
                aliasDialog::rename, linkDialog::link, this::accountLabel);
        navigation = new NavigationController(messages, new NavigationMapper(messages, labels, accountLabels), presenters.listYears(),
                selection, this::selected, aliasDialog::rename, this::navigationLoaded);

        showHealth(messages.get("health.checking"), Tone.NEUTRAL);
        UiContext uiContext = new UiContext(messages, formats, labels, this::accountLabel, categoryNames, presenters.background(),
                presenters.ui(), this);
        uiModules = presenters.uiModules().stream().map(factory -> factory.create(uiContext)).toList();
        for (UiModule module : uiModules) {
            module.views().forEach(view -> {
                uiViews.put(view.id(), view);
                uiModuleOfView.put(view.id(), module);
            });
            uiActions.putAll(module.actions());
        }
        List<UiTopBarItem> topBarItems = uiModules.stream().flatMap(module -> module.topBar().stream()).toList();
        List<UiMenuEntry> toolEntries = new ArrayList<>(
                uiModules.stream().flatMap(module -> module.toolsMenu().stream()).toList());
        Node bottomBar = uiModules.stream().map(UiModule::bottomBar).flatMap(Optional::stream).findFirst()
                .orElseGet(Region::new);
        List<Consumer<List<Path>>> fileDrops = uiModules.stream().map(UiModule::fileDrop)
                .filter(Objects::nonNull).toList();

        pluginViewHosts = () -> uiModules.stream().flatMap(module -> module.pluginViews().stream()).toList();
        movementFilters = new MovementFiltersController(messages, labels, filter);
        filterPanel = new FilterPanelController(messages, filter, () -> panels.right(false),
                this::clearAllFilters, movementFilters.root());
        inspector = new MovementInspectorController(messages,
                new MovementDetailMapper(messages, formats, labels, this::accountLabel, categoryNames::text),
                presenters.movementDetail());
        combinedMovements.setOnRowChosen(this::inspectRow);
        accountMovements.setOnRowChosen(this::inspectRow);
        combinedMovements.setOnExport(() -> exportMovements(presenters.combinedMovements()));
        accountMovements.setOnExport(() -> exportMovements(presenters.accountMovements()));
        activeFilters = new ActiveFiltersController(messages, formats, labels, filter, this::clearScope);

        centerHost.getChildren().add(new EmptyState(messages.get("center.selectHint")));
        List<UiViewSlot> allViews = new ArrayList<>(uiViews.values());
        allViews.add(new UiViewSlot(UiViewIds.ACCOUNTS, messages.get("view.mode.accounts"), Icon.ACCOUNTS, 0,
                () -> centerHost));
        switcher = new ViewSwitcher(messages, centerHost, allViews, this::updateScopeLabel, this::reloadSummary,
                pluginViewHosts.get());
        List<UiViewSlot> menuOrder = switcher.views();
        for (int position = 0; position < menuOrder.size(); position++) {
            presenters.registerViewAction().register(VIEW_PREFIX + menuOrder.get(position).id(),
                    menuOrder.get(position).title(), position);
        }
        scope = new ViewScope(messages, navigation, activeFilters, movementFilters, switcher::viewId, accounts -> {
            loadEagerModules(accounts);
            reloadSummary();
        });
        crossFilter = new CrossFilter(inspector, filter, scope, navigation, switcher, accountView, yearView,
                combinedMovements, accountMovements);
        ObservableValue<String> paletteHint = uiModules.stream().map(UiModule::paletteHint).flatMap(Optional::stream)
                .findFirst().orElseGet(() -> new SimpleStringProperty(""));
        Region bar = TopBar.build(messages, windowTitle(demo), healthPill, topBarItems, TopBar.tools(messages, toolEntries),
                paletteHint, this::openPalette, stage);
        AppShell shell = new AppShell(bar, SidePanels.navigationPanel(messages, switcher, navigation, panels),
                SidePanels.leftRail(messages, switcher, panels), center(), filterPanel.root(),
                SidePanels.rightRail(messages, panels, activeFilters),
                bottomBar instanceof Region region ? region : new StackPane(bottomBar));
        DropOverlay overlay = new DropOverlay(messages.get("import.dropOverlay"));
        StackPane stack = overlay.over(shell);
        StackPane.setAlignment(toasts, Pos.BOTTOM_RIGHT);
        palette = new CommandPalette(messages.get("palette.prompt"), messages.get("palette.empty"));
        stack.getChildren().addAll(toasts, palette);
        FileDrop.install(stack, overlay, paths -> fileDrops.forEach(drop -> drop.accept(paths)));
        stack.getStyleClass().add("arqueo-window-root");
        WindowChrome.install(stage, stack, bar);
        root = stack;
        uiModules.forEach(module -> module.attach(stack));
        paletteCommands = new PaletteCommands(messages, toasts, switcher, panels, activeFilters,
                this::printView, this::suggestAliases, this::movementsExport,
                () -> moreCommands(toolEntries));
        panels.install(shell, stack);

        combinedMovements.start();
        accountMovements.start();
        balanceChart.start();
        documentsTab.start();
        yearView.start();
        aliasDialog.start();
        linkDialog.start();
        uiModules.forEach(UiModule::start);
        inspector.start();
        // The views obey the global filter: they get its current state now and every later change.
        applyFilter();
        filter.addChangeListener(this::applyFilter);
        // The names of the categories reach the movement rows once they are known.
        // Last: it shows the remembered tree and selection, which needs everything above to be connected.
        navigation.start();
    }

    Parent root() {
        return root;
    }

    String windowTitle(boolean demo) {
        return demo ? messages.get("app.title.demo") : messages.get("app.title");
    }

    /** Asks for the years and accounts; the answer arrives through the navigation. */
    void loadNavigation() {
        navigation.load();
        refreshCurrencies();
    }

    /** Asks which currencies the stored ledgers have and gives them to the filter and its bar. */
    private void refreshCurrencies() {
        presenters.currencies().load(currencies -> {
            filter.setAvailableCurrencies(currencies);
            filterPanel.refreshCurrencies();
        });
    }

    /** Hands the global filter to the views that obey it (the other tabs ignore it for now). */
    private void applyFilter() {
        DateRange range = filter.toDateRange();
        String text = filter.textProperty().get();
        presenters.combinedMovements().setGlobalFilter(text, range, filter.movementExtras());
        presenters.accountMovements().setGlobalFilter(text, range, filter.movementExtras());
        presenters.balance().setGlobalRange(range);
        Currency currency = filter.currencyProperty().get();
        balanceChart.preferCurrency(currency == null ? null : currency.getCurrencyCode());
        loadEagerModules(scope.accounts());
        reloadSummary();
    }

    private void updateScopeLabel() {
        scope.updateLabel();
        // Plugins that listen are told which view the user opened (only its id).
        String opened = switcher.plugin().map(PluginViewHost::id).orElse(switcher.viewId());
        uiModules.forEach(module -> module.viewShown(opened));
    }

    /**
     * Exports what a movements table shows to a CSV file the user chooses. The file holds every movement the filters
     * keep (not only the rows the table loads), with the headers in the language of the window.
     */
    private void exportMovements(QueryMovementsPresenter source) {
        Optional<QueryMovementsPresenter.ExportRequest> request = source.exportRequest();
        if (request.isEmpty()) {
            toasts.show(messages.get("export.nothing"), Tone.WARNING);
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle(messages.get("export.chooser.title"));
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(messages.get("export.chooser.csv"), "*.csv"));
        presenters.services().pluginExporters().forEach(exporter -> chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(exporter.label(), "*." + exporter.extension())));
        chooser.setInitialFileName(messages.get("export.movements.fileName"));
        java.io.File chosen = chooser.showSaveDialog(ownerWindow());
        if (chosen == null) {
            return;
        }
        // The format is the one of the filter the user picked, unless the name already ends with a known extension.
        String chosenExtension = chooser.getSelectedExtensionFilter() == null ? "csv"
                : chooser.getSelectedExtensionFilter().getExtensions().getFirst().substring(2);
        String lowerName = chosen.getName().toLowerCase(java.util.Locale.ROOT);
        Path target = lowerName.endsWith("." + chosenExtension) || lowerName.endsWith(".csv")
                || presenters.services().pluginExporters().stream().anyMatch(e -> lowerName.endsWith("." + e.extension()))
                ? chosen.toPath() : chosen.toPath().resolveSibling(chosen.getName() + "." + chosenExtension);
        CodeMessages codes = new CodeMessages(messages);
        MovementExportMapper mapper = new MovementExportMapper(messages, labels,
                id -> accountLabel(id).orElse(messages.get("transfers.account.unknown")));
        presenters.exportMovements().export(request.get(), target, mapper, new Result() {
            @Override
            public void exported(Path file, int rows) {
                toasts.show(messages.get("export.done", rows, file.getFileName().toString()), Tone.SUCCESS);
            }

            @Override
            public void failed(ErrorVm error) {
                toasts.show(messages.get("export.failed", codes.describe(error.code(), error.params())),
                        Tone.DANGER);
            }
        });
    }

    /** The commands the UI plugins add to the palette: their own commands, the tools menu and the importers of plugins. */
    private List<Command> moreCommands(List<UiMenuEntry> toolEntries) {
        List<Command> more = new ArrayList<>(uiModules.stream().flatMap(module -> module.commands().stream()).toList());
        String actions = messages.get("palette.group.action");
        toolEntries.stream().sorted(Comparator.comparingInt(UiMenuEntry::order))
                .forEach(entry -> more.add(new Command(actions, entry.title(), entry.action())));
        return more;
    }

    private void inspectRow(MovementRowVm row) {
        inspector.inspect(new MovementDetailQuery(row.movementId(), row.accountId(), row.date()));
    }

    /** Removes the account or institution limit by selecting the year of the current selection. */
    private void clearScope() {
        scope.clear();
    }

    /** Shows the state of the data in the health pill and the badge of the Audit view. */
    @Override
    public void health(int alerts, boolean severe) {
        showHealth(alerts == 0 ? messages.get("health.ok") : messages.get("health.alerts", alerts),
                alerts == 0 ? Tone.SUCCESS : severe ? Tone.DANGER : Tone.WARNING);
    }

    @Override
    public void badge(String entry, String text) {
        switcher.setBadge(entry, text);
    }

    @Override
    public Window owner() {
        return ownerWindow();
    }

    @Override
    public void open(String action) {
        Runnable run = uiActions.get(action);
        if (run != null) {
            run.run();
        }
    }

    @Override
    public void dataChanged() {
        applyFilter();
    }

    @Override
    public void inspect(UUID movementId, UUID accountId, java.time.LocalDate date) {
        inspector.inspect(new MovementDetailQuery(movementId, accountId, date));
    }

    @Override
    public void drillDown(java.time.YearMonth month, FlowKind kind) {
        crossFilter.toMovements(month.atDay(1), month.atEndOfMonth(), kind);
    }

    @Override
    public void drillDown(FlowKind kind) {
        if (kind == FlowKind.INCOME || kind == FlowKind.EXPENSE) {
            crossFilter.toMovements(filter.toDateRange().from(), filter.toDateRange().to(), kind);
        } else if (kind == FlowKind.INVESTMENT) {
            filter.setMovementExtras(new MovementExtras(
                    Set.of(TransactionType.FUND_DEPOSIT, TransactionType.FUND_WITHDRAWAL), Optional.empty(),
                    Optional.empty(), false, false));
            crossFilter.toMovements(filter.toDateRange().from(), filter.toDateRange().to(), kind);
        }
    }

    /** The modules that read on every change of the scope (the audit feeds the health pill) read it now. */
    private void loadEagerModules(Set<UUID> accounts) {
        UiScope uiScope = new UiScope(filter.currencyProperty().get(), filter.toDateRange(), accounts);
        uiModules.stream().filter(UiModule::eager).forEach(module -> module.load(uiScope));
    }

    private void showHealth(String text, Tone tone) {
        Badge badge = new Badge(text, tone);
        badge.setCursor(javafx.scene.Cursor.HAND);
        badge.setOnMouseClicked(event -> switcher.select(UiViewIds.AUDIT));
        Tooltip.install(badge, new Tooltip(messages.get("health.tooltip")));
        healthPill.getChildren().setAll(badge);
    }

    /** Asks the summary for the currency and range of the global filter; only while it is the one on screen. */
    private void reloadSummary() {
        UiModule module = uiModuleOfView.get(switcher.viewId());
        if (module != null && !module.eager()) {
            module.load(new UiScope(filter.currencyProperty().get(), filter.toDateRange(), scope.accounts()));
        }
    }

    // ------------------------------------------------------------------------ startup check

    /** What each shortcut action does in this window: its own actions and those of the modules. */
    @Override
    public Map<String, Runnable> actions() {
        Map<String, Runnable> handlers = new HashMap<>();
        handlers.put(PALETTE, this::openPalette);
        handlers.put(LEFT_PANEL, panels::toggleLeft);
        handlers.put(RIGHT_PANEL, panels::toggleRight);
        handlers.putAll(uiActions);
        for (UiViewSlot view : switcher.views()) {
            handlers.put(VIEW_PREFIX + view.id(), () -> switcher.select(view.id()));
        }
        for (PluginViewHost view : pluginViewHosts.get()) {
            handlers.put(PLUGIN_VIEW_PREFIX + view.id(), () -> switcher.select(view));
        }
        return handlers;
    }

    private void openPalette() {
        palette.open(paletteCommands.commands());
    }

    /** Shows one of the views in the centre, as if the user had chosen it in the menu. */
    void selectView(String viewId) {
        switcher.select(viewId);
    }

    /** Developer screenshots: shows the plugin view with that id. */
    void selectPluginView(String id) {
        pluginViewHosts.get().stream().filter(view -> view.id().equals(id)).findFirst().ifPresent(switcher::select);
    }

    /** The user plugins started or stopped: the modules refresh what depends on them, then the menu lists the views. */
    @Override
    public void pluginViewsChanged() {
        uiModules.forEach(UiModule::pluginsChanged);
        switcher.setPlugins(pluginViewHosts.get());
    }

    @Override
    public <T> T service(Class<T> type) {
        return presenters.services().uiService(type);
    }

    @Override
    public SupportedLanguage language() {
        return language;
    }

    @Override
    public void chooseLanguage(SupportedLanguage chosen) {
        onLanguageChosen.accept(chosen);
    }

    @Override
    public List<UiSettingsSection> settingsSections() {
        return uiModules.stream().flatMap(module -> module.settingsSections().stream()).toList();
    }

    @Override
    public List<UiSettingsPage> settingsPages() {
        return uiModules.stream().flatMap(module -> module.settingsPages().stream()).toList();
    }

    @Override
    public void toast(String text, Tone tone) {
        toasts.show(text, tone);
    }

    /** Developer screenshots: opens the inspector on the first movement of the account in view. */
    void selectFirstMovement() {
        accountMovements.selectFirstRow();
    }

    CompletableFuture<Void> navigationLoaded() {
        return navigation.loaded();
    }

    Optional<YearNode> firstYear() {
        return navigation.firstYear();
    }

    Optional<InstitutionNode> firstInstitution(int year) {
        return navigation.firstInstitution(year);
    }

    Optional<AccountNode> firstAccount(int year, String institutionCode) {
        return navigation.firstAccount(year, institutionCode);
    }

    /** Selects the year and completes when its overview and combined table have answered. */
    CompletableFuture<Void> selectAndAwait(YearNode year) {
        CompletableFuture<Void> answered = yearView.expectResult();
        navigation.select(year);
        return answered;
    }

    /** Selects the institution and completes when its filtered overview and combined table have answered. */
    CompletableFuture<Void> selectAndAwait(InstitutionNode institution) {
        CompletableFuture<Void> answered = yearView.expectResult();
        navigation.select(institution);
        return answered;
    }

    /** Selects the account and completes when its movements have answered. */
    CompletableFuture<Void> selectAndAwait(AccountNode account) {
        CompletableFuture<Void> answered = accountMovements.expectResult();
        navigation.select(account);
        return answered;
    }

    /** Opens the Documents and the Balance chart tab of the selected account and completes when both answered. */
    CompletableFuture<Void> checkAccountTabs() {
        return accountView.checkDocuments()
                .thenComposeAsync(ignored -> accountView.checkBalance(), javafx.application.Platform::runLater);
    }

    // ------------------------------------------------------------------------------ selection

    private void selected(NavNode node) {
        boolean sameAsShown = node.equals(scope.shown());
        boolean restored = node.equals(restoreTarget);
        restoreTarget = null;
        boolean reload = !sameAsShown && !restored;
        widenRangeToInclude(node.year());
        scope.show(node);
        switch (node) {
            case YearNode year -> {
                switcher.showAccountsContent(yearView.root());
                if (reload) {
                    yearView.show(year.year());
                }
                combinedMovements.setAccountChoices(accountChoices(year));
            }
            case InstitutionNode institution -> {
                switcher.showAccountsContent(yearView.root());
                if (reload) {
                    yearView.show(institution.year(), institution.institutionCode(), institution.label(),
                            scope.accountIds(institution));
                }
                combinedMovements.setAccountChoices(accountChoices(institution));
            }
            case AccountNode account -> {
                switcher.showAccountsContent(accountView.root());
                if (reload) {
                    accountView.show(account);
                } else {
                    accountView.label(account);
                }
            }
        }
        scope.mayHaveChanged();
    }

    /**
     * The default range is the current year to date, which hides every earlier year the user picks in the tree. When
     * the year has no day inside the active range the range is opened to all dates instead of showing an empty table.
     */
    private void widenRangeToInclude(int year) {
        DateRange range = filter.toDateRange();
        boolean outside = range.to().getYear() < year || range.from().getYear() > year;
        if (outside) {
            filter.select(RangeKind.ALL);
        }
    }

    /** Called with every new navigation: keeps the account choices of the table of the shown year in step. */
    private void navigationLoaded(NavigationVm loaded) {
        CompletableFuture<Void> refreshed = navigationRefresh;
        navigationRefresh = null;
        if (refreshed != null) {
            refreshed.complete(null);
        }
        if (scope.shown() != null) {
            combinedMovements.setAccountChoices(accountChoices(scope.shown()));
        }
    }

    private Window ownerWindow() {
        return root.getScene() == null ? null : root.getScene().getWindow();
    }

    private void openAccount(int year, UUID accountId) {
        navigation.select(NavigationController.accountKey(year, accountId));
    }

    /** After an import: reloads the navigation and the data of what is selected (it may have new statements). */
    @Override
    public void importFinished() {
        navigationRefresh = new CompletableFuture<>();
        navigation.load();
        refreshCurrencies();
        reloadSummary();
        uiModules.forEach(UiModule::refresh);
        NavNode shown = scope.shown();
        if (shown instanceof YearNode || shown instanceof InstitutionNode) {
            yearView.reload();
            presenters.combinedMovements().refresh();
        } else if (shown instanceof AccountNode) {
            presenters.accountMovements().refresh();
            accountView.reload();
        }
    }

    /** The module of that class, when a UI plugin of it is running (developer tools reach modules through this). */
    @Override
    public <T extends UiModule> Optional<T> module(Class<T> type) {
        return uiModules.stream().filter(type::isInstance).map(type::cast).findFirst();
    }

    /** Completes when the navigation refresh that followed the last import is over. */
    CompletableFuture<Void> navigationRefreshed() {
        return navigationRefresh == null ? CompletableFuture.completedFuture(null) : navigationRefresh;
    }

    private List<AccountNode> allAccounts() {
        return navigation.allAccounts();
    }

    /** The name an account is shown with, when it is in the navigation. */
    private java.util.Optional<String> accountLabel(UUID accountId) {
        return navigation.allAccounts().stream()
                .filter(account -> account.accountId().equals(accountId))
                .map(AccountNode::label)
                .findFirst();
    }

    private void aliasChanged() {
        navigation.load();
        yearView.reload();
    }

    /** The accounts the combined table can be filtered by: those of the year, or of the selected institution. */
    private List<AccountRef> accountChoices(NavNode node) {
        List<AccountNode> accounts = node instanceof InstitutionNode institution
                ? navigation.accountsOf(institution.year(), institution.institutionCode())
                : navigation.accountsOf(node.year());
        return accounts.stream()
                .map(account -> new AccountRef(account.accountId(), account.label(), account.tooltip()))
                .toList();
    }

    // ------------------------------------------------------------------------------------ frame

    /** Prints what the centre shows (see {@link ViewPrinter}) and tells the user how it ended. */
    private void printView() {
        Node content = switcher.current();
        switch (ViewPrinter.print(content, ownerWindow())) {
            case NO_PRINTER -> toasts.show(messages.get("print.noPrinter"), Tone.WARNING);
            case DONE -> toasts.show(messages.get("print.done"), Tone.SUCCESS);
            case FAILED -> toasts.show(messages.get("print.failed"), Tone.DANGER);
            case CANCELLED -> {
                // The user closed the dialog: nothing to say.
            }
        }
    }

    /** Names every account that has no alias after its institution, kind and last digits. */
    private void suggestAliases() {
        List<AccountNode> distinct = new ArrayList<>(navigation.allAccounts().stream()
                .collect(Collectors.toMap(AccountNode::accountId, account -> account, (first, second) -> first,
                        java.util.LinkedHashMap::new))
                .values());
        int named = aliasDialog.suggestMissing(distinct);
        toasts.show(named == 0 ? messages.get("alias.suggest.none") : messages.get("alias.suggest.done", named),
                named == 0 ? Tone.WARNING : Tone.SUCCESS);
    }

    /** The export of the movements on screen, when the accounts content is the one showing. */
    private Optional<Runnable> movementsExport() {
        NavNode shown = scope.shown();
        if (!UiViewIds.ACCOUNTS.equals(switcher.viewId()) || shown == null) {
            return Optional.empty();
        }
        return Optional.of(() -> exportMovements(
                shown instanceof AccountNode ? presenters.accountMovements() : presenters.combinedMovements()));
    }

    /** Removes every filter: the range, the search text and the account limit. */
    public void clearAllFilters() {
        activeFilters.clearAll();
    }

    private Region center() {
        // The inspector slides over the right side of the centre.
        StackPane centerStack = new StackPane(centerHost, inspector.root());
        centerStack.getStyleClass().add("uk-sheet");
        StackPane.setAlignment(inspector.root(), Pos.CENTER_RIGHT);
        VBox box = new VBox(8, activeFilters.root(), centerStack);
        box.setPadding(new Insets(12, 0, 0, 0));
        box.getStyleClass().add("arqueo-center");
        VBox.setVgrow(centerStack, Priority.ALWAYS);
        return box;
    }
}
