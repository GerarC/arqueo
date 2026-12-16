package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app;

import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.model.MovementDetailQuery;
import io.github.gerarc.arqueo.domain.movement.model.MovementDirection;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller.AccountAliasController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller.AccountLinkController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller.AccountViewController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.mapper.AccountLabelMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.AccountRef;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.CrossFilter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.PaletteCommands;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.PanelLayout;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.controller.KeybindingsController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.controller.ShortcutBinder;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.SidePanels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.TopBar;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.ViewScope;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.frame.ViewSwitcher;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.model.ViewMode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.PluginViewHost;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.ViewModeLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.ViewPrinter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.controller.BalanceChartController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.mapper.BalanceMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.controller.BehaviourController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.mapper.BehaviourMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.controller.ClassificationController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.CategoryNames;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.ClassificationErrors;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.ClassificationMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.LayoutPreference;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.ThemePreference;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.controller.DocumentsController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.mapper.DocumentsMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller.ActiveFiltersController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller.FilterPanelController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller.MovementFiltersController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.DashboardFilter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.MovementExtras;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.*;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.controller.ImportBarController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.mapper.ImportResultMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.model.Observed;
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
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.RangeKind;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.YearNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.controller.PluginsController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.presenter.SelectionState;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavigationVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.controller.YearOverviewController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.mapper.YearOverviewMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.privacy.controller.PrivacyController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.controller.BudgetsTab;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.controller.ComparisonTab;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.controller.FlowTab;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.controller.PlanningController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.mapper.BudgetsMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.mapper.ComparisonMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.mapper.FlowMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.controller.ProfileController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.mapper.ProfileMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.controller.RecurringController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.mapper.RecurringMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.settings.controller.SettingsController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.controller.SummaryController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.mapper.SummaryMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.controller.TaxController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.mapper.TaxMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.controller.InternalTransfersController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.mapper.InternalTransferMapper;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.atom.IconButton;
import io.github.gerarc.arqueo.uikit.component.molecule.DropOverlay;
import io.github.gerarc.arqueo.uikit.component.molecule.NavMenu;
import io.github.gerarc.arqueo.uikit.component.molecule.ToastHost;
import io.github.gerarc.arqueo.uikit.component.molecule.WindowControls;
import io.github.gerarc.arqueo.uikit.component.organism.CommandPalette;
import io.github.gerarc.arqueo.uikit.component.organism.model.Command;
import io.github.gerarc.arqueo.uikit.component.template.AppShell;
import io.github.gerarc.arqueo.uikit.theme.ThemeManager;
import io.github.gerarc.arqueo.uikit.theme.ThemeVariant;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.uikit.util.dnd.FileDrop;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import io.github.gerarc.arqueo.uikit.util.window.WindowChrome;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_LEFT_PANEL;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_PALETTE;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_PRIVACY;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_RIGHT_PANEL;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.ACTION_SETTINGS;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.PLUGIN_VIEW_ACTION_PREFIX;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.keybinding.utils.constants.KeybindingConstants.VIEW_ACTION_PREFIX;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.constants.MainWindowConstants.NARROW_WIDTH;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app.utils.constants.MainWindowConstants.RAIL_WIDTH;

/**
 * The one window of the application, built in code so every text goes through the message bundles: toolbar,
 * navigation tree, the centre for the selection (year overview or one account) and the results area. A language
 * change builds a new instance, which attaches to the same presenters and selection state.
 */
final class MainWindow {

    private final Messages messages;
    private final EnumLabels labels;
    private final SelectionState selection;
    private final Parent root;
    private final Presenters presenters;
    private final ImportBarController importBar;
    private final DashboardFilter filter;
    private final FilterPanelController filterPanel;
    private final MovementFiltersController movementFilters;
    private final SettingsController settingsView;
    private final PluginsController pluginsView;
    private final ShortcutBinder shortcuts;
    /** One host per view contribution, kept while the plugin runs so its view keeps its state. */
    private final Map<io.github.gerarc.arqueo.pluginapi.infrastructure.entrypoints.javafx.view.model.ViewContribution,
            PluginViewHost> pluginViewHosts = new LinkedHashMap<>();
    private final KeybindingsController keybindingsView;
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
    private final InternalTransfersController transfersWindow;
    private final ClassificationController classificationWindow;
    private final TaxController taxWindow;
    private final SummaryController summaryView;
    private final List<UiModule> uiModules;
    private final Map<String, UiViewSlot> uiViews = new HashMap<>();
    private final BehaviourController behaviourView;
    private final RecurringController recurringView;
    private final ProfileController profileView;
    private final PlanningController planningView;
    /** Holds the health pill; a tone change builds a new badge instead of restyling the old one. */
    private final StackPane healthPill = new StackPane();
    private final io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.PanelPreference panelPreference;
    private final io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.controller.PanelController panelView;
    private final io.github.gerarc.arqueo.pluginapi.infrastructure.entrypoints.javafx.view.model.ViewContribution panelContribution;
    /** The status items plugins contribute, shown beside the health pill. */
    private final io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.controller.PluginStatusItems pluginStatus =
            new io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.controller.PluginStatusItems();
    private final javafx.scene.layout.HBox healthArea = new javafx.scene.layout.HBox(6, healthPill, pluginStatus.root());
    private final PrivacyController privacy;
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

        transfersWindow = new InternalTransfersController(messages, presenters.transfersList(),
                presenters.transfersDetect(), presenters.transfersRemove(),
                new InternalTransferMapper(messages, formats, this::accountLabel), this::ownerWindow);

        transfersWindow.onMatchesChanged(this::reloadSummary);
        classificationWindow = new ClassificationController(messages, labels, presenters.classification(),
                new ClassificationMapper(messages, formats, labels, categoryNames, this::accountLabel),
                new ClassificationErrors(messages), categoryNames, this::ownerWindow);
        // A rule or a classification changed: the movements, the audit and the summaries are read again.
        classificationWindow.onChanged(this::applyFilter);
        taxWindow = new TaxController(messages, new TaxMapper(messages, formats, this::accountLabel), presenters.tax(),
                this::ownerWindow);
        summaryView = new SummaryController(messages, formats,
                new SummaryMapper(messages, formats, this::accountLabel), presenters.summary());
        behaviourView = new BehaviourController(messages, formats, new BehaviourMapper(messages, formats),
                presenters.behaviour());
        recurringView = new RecurringController(messages, formats, new RecurringMapper(messages, formats),
                presenters.recurring());
        profileView = new ProfileController(messages, formats, new ProfileMapper(messages), presenters.profile());
        planningView = new PlanningController(java.util.List.of(
                new ComparisonTab(messages, formats, new ComparisonMapper(messages, formats),
                        presenters.planningComparison()),
                new BudgetsTab(messages, formats, new BudgetsMapper(messages, formats.formatLocale()),
                        presenters.budgetProgress(), presenters.saveBudget(), presenters.deleteBudget(),
                        this::ownerWindow),
                new FlowTab(messages, new MoneyFormat(formats), new FlowMapper(messages, new MoneyFormat(formats)),
                        presenters.flowDiagram())));
        showHealth(messages.get("health.checking"), Tone.NEUTRAL);
        UiContext uiContext = new UiContext(messages, formats, labels, this::accountLabel, presenters.background(),
                presenters.ui(), transfersWindow::open, this::healthChanged, this::badgeChanged);
        uiModules = presenters.uiModules().stream().map(factory -> factory.create(uiContext)).toList();
        uiModules.forEach(module -> module.views().forEach(view -> uiViews.put(view.id(), view)));

        importBar = new ImportBarController(messages, presenters.importing(), this::ownerWindow);
        privacy = new PrivacyController(messages);
        pluginsView = new PluginsController(messages, presenters.plugins(), this::ownerWindow);
        panelPreference = new io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.PanelPreference();
        panelView = new io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.controller.PanelController(
                messages, presenters.plugins().panel(), panelPreference, this::ownerWindow);
        panelContribution = new io.github.gerarc.arqueo.pluginapi.infrastructure.entrypoints.javafx.view.model.ViewContribution(
                io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.utils.constants.PanelConstants.VIEW_ID,
                messages.get("panel.title"), panelView::root);
        if (panelPreference.enabled()) {
            pluginViewHosts.put(panelContribution, new PluginViewHost(panelContribution, messages));
        }
        presenters.plugins().views().get().forEach(view -> pluginViewHosts.put(view, new PluginViewHost(view, messages)));
        shortcuts = new ShortcutBinder(this::shortcutHandlers, presenters.keybindings().list());
        keybindingsView = new KeybindingsController(messages, presenters.keybindings(), shortcuts::reload);
        settingsView = new SettingsController(messages, labels, current, onLanguageChosen, privacy.enabledProperty(),
                panelPreference.enabled(), this::panelToggled,
                classificationWindow::open, pluginsView.root(), keybindingsView.root(), this::ownerWindow);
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
        switcher = new ViewSwitcher(messages, centerHost, this::viewRoot, this::updateScopeLabel, this::reloadSummary,
                List.copyOf(pluginViewHosts.values()));
        presenters.plugins().onNotice().accept(notice -> javafx.application.Platform.runLater(() -> toasts.show(
                messages.get("plugins.notice", notice.pluginId(), notice.message()), switch (notice.level()) {
                    case "ERROR" -> Tone.DANGER;
                    case "WARNING" -> Tone.WARNING;
                    default -> Tone.NEUTRAL;
                })));
        presenters.plugins().onChange().accept(() -> javafx.application.Platform.runLater(this::pluginsChanged));
        pluginStatus.show(presenters.plugins().statusItems().get());
        scope = new ViewScope(messages, navigation, activeFilters, movementFilters, switcher::mode, accounts -> {
            uiModules.forEach(module -> module.load(filter.toDateRange(), accounts));
            reloadSummary();
        });
        crossFilter = new CrossFilter(inspector, filter, scope, navigation, switcher, accountView, yearView,
                combinedMovements, accountMovements);
        summaryView.setOnMovementChosen(row -> inspector.inspect(
                new MovementDetailQuery(row.movementId(), row.accountId(), row.date())));
        summaryView.setOnMonthChosen((month, kind) -> crossFilter.toMovements(month.atDay(1), month.atEndOfMonth(), kind));
        summaryView.setOnKindChosen(kind -> {
            if (kind == FlowKind.INCOME || kind == FlowKind.EXPENSE) {
                crossFilter.toMovements(filter.toDateRange().from(), filter.toDateRange().to(), kind);
            } else if (kind == FlowKind.INVESTMENT) {
                filter.setMovementExtras(new MovementExtras(
                        Set.of(TransactionType.FUND_DEPOSIT, TransactionType.FUND_WITHDRAWAL), Optional.empty(),
                        Optional.empty(), false, false));
                crossFilter.toMovements(filter.toDateRange().from(), filter.toDateRange().to(), kind);
            }
        });
        Region bar = TopBar.build(messages, windowTitle(demo), healthArea, privacy, importBar, shortcuts.paletteHint(), this::openPalette,
                transfersWindow::open, classificationWindow::open, taxWindow::open, settingsView::open, stage);
        AppShell shell = new AppShell(bar, SidePanels.navigationPanel(messages, switcher, navigation, panels),
                SidePanels.leftRail(messages, switcher, panels), center(), filterPanel.root(),
                SidePanels.rightRail(messages, panels, activeFilters), importBar.root());
        DropOverlay overlay = new DropOverlay(messages.get("import.dropOverlay"));
        StackPane stack = overlay.over(shell);
        StackPane.setAlignment(toasts, Pos.BOTTOM_RIGHT);
        palette = new CommandPalette(messages.get("palette.prompt"), messages.get("palette.empty"));
        stack.getChildren().addAll(toasts, palette);
        FileDrop.install(stack, overlay, importBar::dropped);
        stack.getStyleClass().add("arqueo-window-root");
        WindowChrome.install(stage, stack, bar);
        root = stack;
        privacy.attach(stack);
        paletteCommands = new PaletteCommands(messages, toasts, switcher, privacy, panels, importBar,
                activeFilters, transfersWindow::open, classificationWindow::open, taxWindow::open, settingsView::open,
                this::printView,
                this::suggestAliases, this::movementsExport, this::pluginImportCommands);
        panels.install(shell, stack);
        shortcuts.attach(stack);

        combinedMovements.start();
        accountMovements.start();
        balanceChart.start();
        documentsTab.start();
        yearView.start();
        aliasDialog.start();
        linkDialog.start();
        transfersWindow.start();
        summaryView.start();
        uiModules.forEach(UiModule::start);
        inspector.start();
        behaviourView.start();
        recurringView.start();
        profileView.start();
        planningView.start();
        importBar.start(new ImportResultMapper(messages, formats, labels, codes), this::importFinished);
        // The views obey the global filter: they get its current state now and every later change.
        applyFilter();
        filter.addChangeListener(this::applyFilter);
        // The names of the categories reach the movement rows once they are known.
        classificationWindow.loadCategories(this::applyFilter);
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
        uiModules.forEach(module -> module.load(range, scope.accounts()));
        reloadSummary();
    }

    private void updateScopeLabel() {
        scope.updateLabel();
        // Plugins that listen are told which view the user opened (only its id).
        presenters.plugins().viewOpened().accept(switcher.plugin().map(PluginViewHost::id)
                .orElse(switcher.mode().name().toLowerCase(java.util.Locale.ROOT)));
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
        presenters.plugins().exporters().get().forEach(exporter -> chooser.getExtensionFilters().add(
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
                || presenters.plugins().exporters().get().stream().anyMatch(e -> lowerName.endsWith("." + e.extension()))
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

    /** One palette command per file format the running plugins can import. */
    private java.util.List<io.github.gerarc.arqueo.uikit.component.organism.model.Command> pluginImportCommands() {
        String group = messages.get("palette.group.action");
        return presenters.plugins().importers().get().stream().map(importer ->
                new io.github.gerarc.arqueo.uikit.component.organism.model.Command(group,
                        messages.get("plugins.import.command", importer.label()), () -> importWithPlugin(importer)))
                .toList();
    }

    private void importWithPlugin(io.github.gerarc.arqueo.domain.importing.model.ImporterInfo importer) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(messages.get("plugins.import.chooser", importer.label()));
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(importer.label(), "*." + importer.extension()));
        java.io.File chosen = chooser.showOpenDialog(ownerWindow());
        if (chosen == null) {
            return;
        }
        CodeMessages codes = new CodeMessages(messages);
        presenters.plugins().importFile().importFile(importer.id(), chosen.toPath(), result -> {
            switch (result) {
                case io.github.gerarc.arqueo.domain.importing.model.Imported imported -> {
                    toasts.show(messages.get("plugins.import.done", imported.newMovements()), Tone.SUCCESS);
                    importFinished();
                }
                case io.github.gerarc.arqueo.domain.importing.model.AlreadyImported ignored ->
                        toasts.show(messages.get("plugins.import.already"), Tone.WARNING);
                case io.github.gerarc.arqueo.domain.importing.model.Failed failed ->
                        toasts.show(messages.get("plugins.import.failed", codes.describe(failed.code(), failed.params())),
                                Tone.DANGER);
                default -> toasts.show(messages.get("plugins.import.failed", result.getClass().getSimpleName()),
                        Tone.DANGER);
            }
        }, error -> toasts.show(messages.get("plugins.import.failed", codes.describe(error.code(), error.params())),
                Tone.DANGER));
    }

    private void inspectRow(MovementRowVm row) {
        inspector.inspect(new MovementDetailQuery(row.movementId(), row.accountId(), row.date()));
    }

    /** Removes the account or institution limit by selecting the year of the current selection. */
    private void clearScope() {
        scope.clear();
    }

    /** Shows the state of the data in the health pill and the badge of the Audit view. */
    private void healthChanged(int alerts, boolean severe) {
        showHealth(alerts == 0 ? messages.get("health.ok") : messages.get("health.alerts", alerts),
                alerts == 0 ? Tone.SUCCESS : severe ? Tone.DANGER : Tone.WARNING);
    }

    /** A UI plugin sets or clears the badge of the menu entry with that id. */
    private void badgeChanged(String entry, String text) {
        switcher.setBadge(ViewMode.valueOf(entry.toUpperCase(Locale.ROOT)), text);
    }

    /** The root of a view a UI plugin contributed. */
    private Node uiViewRoot(ViewMode viewMode) {
        UiViewSlot slot = uiViews.get(viewMode.name().toLowerCase(Locale.ROOT));
        if (slot == null) {
            throw new IllegalStateException("no UI plugin contributed the view " + viewMode);
        }
        return slot.root().get();
    }

    private void showHealth(String text, Tone tone) {
        Badge badge = new Badge(text, tone);
        badge.setCursor(javafx.scene.Cursor.HAND);
        badge.setOnMouseClicked(event -> switcher.select(ViewMode.AUDIT));
        Tooltip.install(badge, new Tooltip(messages.get("health.tooltip")));
        healthPill.getChildren().setAll(badge);
    }

    /** Asks the summary for the currency and range of the global filter; only while it is the one on screen. */
    private void reloadSummary() {
        Currency currency = filter.currencyProperty().get();
        DateRange range = filter.toDateRange();
        Set<UUID> accounts = scope.accounts();
        switch (switcher.mode()) {
            case SUMMARY -> summaryView.load(currency, range, accounts);
            case BEHAVIOUR -> behaviourView.load(currency, range, accounts);
            case RECURRING -> recurringView.load(currency, range, accounts);
            case PROFILE -> profileView.load(currency, range, accounts);
            case PLANNING -> planningView.load(currency, range, accounts);
            default -> { }
        }
    }

    /** The root of a view that obeys the global filter. */
    private Node viewRoot(ViewMode viewMode) {
        return switch (viewMode) {
            case SUMMARY -> summaryView.root();
            case BEHAVIOUR -> behaviourView.root();
            case RECURRING -> recurringView.root();
            case PROFILE -> profileView.root();
            case PLANNING -> planningView.root();
            case DOCUMENTS, RECONCILIATION, AUDIT -> uiViewRoot(viewMode);
            case ACCOUNTS, PLUGIN -> throw new IllegalArgumentException("not a view of the global filter: " + viewMode);
        };
    }

    // ------------------------------------------------------------------------ startup check

    /** What each shortcut action does in this window; the actions themselves are registered with the presenters. */
    private Map<String, Runnable> shortcutHandlers() {
        Map<String, Runnable> handlers = new HashMap<>();
        handlers.put(ACTION_PALETTE, this::openPalette);
        handlers.put(ACTION_LEFT_PANEL, panels::toggleLeft);
        handlers.put(ACTION_RIGHT_PANEL, panels::toggleRight);
        handlers.put(ACTION_SETTINGS, () -> settingsView.open());
        handlers.put(ACTION_PRIVACY, () -> privacy.enabledProperty().set(!privacy.enabledProperty().get()));
        for (ViewMode view : ViewMode.builtIn()) {
            handlers.put(VIEW_ACTION_PREFIX + view.name().toLowerCase(Locale.ROOT), () -> switcher.select(view));
        }
        for (PluginViewHost view : pluginViewHosts.values()) {
            handlers.put(PLUGIN_VIEW_ACTION_PREFIX + view.id(), () -> switcher.select(view));
        }
        presenters.keybindings().pluginHandlers().forEach((id, handler) -> handlers.put(id, () -> {
            try {
                handler.run();
            } catch (RuntimeException | LinkageError e) {
                toasts.show(messages.get("plugin.action.failed", id), Tone.WARNING);
            }
        }));
        return handlers;
    }

    private void openPalette() {
        palette.open(paletteCommands.commands());
    }

    /** Shows one of the views in the centre, as if the user had chosen it in the menu. */
    void selectView(ViewMode viewMode) {
        switcher.select(viewMode);
    }

    /** Developer screenshots: shows the plugin view with that id. */
    void selectPluginView(String id) {
        pluginViewHosts.values().stream().filter(view -> view.id().equals(id)).findFirst().ifPresent(switcher::select);
    }

    /**
     * Plugins started or stopped: the views of the stopped ones leave the menu (if one was on screen the accounts view
     * comes back), the new ones are listed, and the shortcuts are bound again.
     */
    private void pluginsChanged() {
        pluginStatus.show(presenters.plugins().statusItems().get());
        var views = new java.util.ArrayList<>(presenters.plugins().views().get());
        if (panelPreference.enabled()) {
            views.add(panelContribution);
        }
        pluginViewHosts.keySet().removeIf(view -> !views.contains(view));
        views.forEach(view -> pluginViewHosts.computeIfAbsent(view, added -> new PluginViewHost(added, messages)));
        if (panelPreference.enabled()) {
            panelView.refresh();
        }
        switcher.setPlugins(List.copyOf(pluginViewHosts.values()));
        shortcuts.reload();
    }

    /** The user turned "My panel" on or off in Settings. */
    private void panelToggled(boolean enabled) {
        panelPreference.setEnabled(enabled);
        pluginsChanged();
    }

    /** Developer screenshots: opens the Settings window and returns its stage. */
    javafx.stage.Stage openSettingsForScreenshot() {
        settingsView.open();
        return settingsView.window().stage();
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
    private void importFinished() {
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

    /**
     * Imports the paths through the window's own import area and completes, after the navigation was refreshed,
     * with what that area showed (exceptionally when the import failed).
     */
    CompletableFuture<Observed> importAndAwait(List<Path> paths) {
        return importBar.importAndObserve(paths).thenComposeAsync(observed -> {
            CompletableFuture<Void> refreshed = navigationRefresh == null
                    ? CompletableFuture.completedFuture(null) : navigationRefresh;
            return refreshed.thenApply(ignored -> observed);
        }, javafx.application.Platform::runLater);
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
        if (switcher.mode() != ViewMode.ACCOUNTS || shown == null) {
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
