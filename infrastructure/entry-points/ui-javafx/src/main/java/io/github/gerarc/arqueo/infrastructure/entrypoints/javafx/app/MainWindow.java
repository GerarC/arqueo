package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.controller.AuditViewsController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.LayoutPreference;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller.ActiveFiltersController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller.FilterPanelController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller.MovementFiltersController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.MovementExtras;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.settings.controller.SettingsController;
import io.github.gerarc.arqueo.uikit.component.atom.IconButton;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.movement.model.MovementDetailQuery;
import io.github.gerarc.arqueo.domain.movement.model.MovementDirection;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.controller.ClassificationController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.controller.TaxController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.mapper.TaxMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.CategoryNames;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.ClassificationErrors;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper.ClassificationMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.controller.MovementInspectorController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.mapper.MovementDetailMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel.MovementRowVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.mapper.MovementExportMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.presenter.ExportMovementsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.presenter.QueryMovementsPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.privacy.controller.PrivacyController;
import io.github.gerarc.arqueo.uikit.component.molecule.ToastHost;
import javafx.stage.FileChooser;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.ThemePreference;
import io.github.gerarc.arqueo.uikit.component.organism.CommandPalette;
import io.github.gerarc.arqueo.uikit.theme.ThemeManager;
import io.github.gerarc.arqueo.uikit.theme.ThemeVariant;
import java.util.ArrayList;
import javafx.print.PageLayout;
import javafx.print.PrinterJob;
import javafx.scene.transform.Scale;
import java.time.LocalDate;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.controller.BehaviourController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.mapper.BehaviourMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.controller.ProfileController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.mapper.ProfileMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.controller.RecurringController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.mapper.RecurringMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.mapper.AuditMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.audit.viewmodel.AuditVm;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.scene.Node;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller.AccountAliasController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller.AccountLinkController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller.AccountViewController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.mapper.AccountLabelMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.AccountRef;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.controller.BalanceChartController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.mapper.BalanceMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.controller.DocumentsController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.documents.mapper.DocumentsMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.model.DashboardFilter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.controller.ImportBarController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.importing.mapper.ImportResultMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.controller.MovementsController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.mapper.MovementRowMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.controller.NavigationController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.mapper.NavigationMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.presenter.SelectionState;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavNode.AccountNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavNode.InstitutionNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavNode.YearNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavigationVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.controller.YearOverviewController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.mapper.YearOverviewMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.controller.SummaryController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.mapper.SummaryMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.controller.InternalTransfersController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.transfers.mapper.InternalTransferMapper;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.molecule.NavMenu;
import io.github.gerarc.arqueo.uikit.component.template.AppShell;
import io.github.gerarc.arqueo.uikit.component.molecule.DropOverlay;
import io.github.gerarc.arqueo.uikit.util.window.WindowChrome;
import io.github.gerarc.arqueo.uikit.component.molecule.WindowControls;
import io.github.gerarc.arqueo.uikit.util.dnd.FileDrop;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * The one window of the application, built in code so every text goes through the message bundles: toolbar,
 * navigation tree, the centre for the selection (year overview or one account) and the results area. A language
 * change builds a new instance, which attaches to the same presenters and selection state.
 */
final class MainWindow {

    /** What the centre area shows: the selection of the tree, or one of the views of the global filter. */
    private enum ViewMode { ACCOUNTS, SUMMARY, BEHAVIOUR, RECURRING, PROFILE, DOCUMENTS, RECONCILIATION, AUDIT, SETTINGS }

    /** Below this window width the filters panel folds itself (until the window is wide again). */
    private static final double NARROW_WIDTH = 900;
    /** Width of the icon rail that stays at the edge of a folded side panel. */
    private static final double RAIL_WIDTH = 44;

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
    private final LayoutPreference layout = new LayoutPreference();
    private AppShell shell;
    /** True when the filters panel is folded because the window is narrow, not because the user chose it. */
    private boolean autoCollapsedRight;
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
    private final AuditViewsController auditViews;
    private final BehaviourController behaviourView;
    private final RecurringController recurringView;
    private final ProfileController profileView;
    /** Holds the health pill; a tone change builds a new badge instead of restyling the old one. */
    private final StackPane healthPill = new StackPane();
    private NavMenu<ViewMode> viewMenu;
    private final PrivacyController privacy;
    private final ToastHost toasts = new ToastHost();
    private final CommandPalette palette;
    private final MovementInspectorController inspector;
    private final ActiveFiltersController activeFilters;
    private Set<UUID> appliedScope = Set.of();
    private ViewMode mode = ViewMode.ACCOUNTS;
    private List<javafx.scene.Node> accountsCenter = List.of();
    private NavNode shown;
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
        showHealth(messages.get("health.checking"), Tone.NEUTRAL);
        auditViews = new AuditViewsController(messages, new AuditMapper(messages, formats, labels, this::accountLabel),
                presenters.audit(), transfersWindow::open, this::healthChanged);

        importBar = new ImportBarController(messages, presenters.importing(), this::ownerWindow);
        privacy = new PrivacyController(messages);
        settingsView = new SettingsController(messages, labels, current, onLanguageChosen, privacy.enabledProperty(),
                classificationWindow::open);
        movementFilters = new MovementFiltersController(messages, labels, filter);
        filterPanel = new FilterPanelController(messages, filter, () -> userRight(false),
                this::clearAllFilters, movementFilters.root());
        inspector = new MovementInspectorController(messages,
                new MovementDetailMapper(messages, formats, labels, this::accountLabel, categoryNames::text),
                presenters.movementDetail());
        combinedMovements.setOnRowChosen(this::inspectRow);
        accountMovements.setOnRowChosen(this::inspectRow);
        combinedMovements.setOnExport(() -> exportMovements(presenters.combinedMovements()));
        accountMovements.setOnExport(() -> exportMovements(presenters.accountMovements()));
        summaryView.setOnMovementChosen(row -> inspector.inspect(
                new MovementDetailQuery(row.movementId(), row.accountId(), row.date())));
        summaryView.setOnMonthChosen((month, kind) -> jumpToMovements(month.atDay(1), month.atEndOfMonth(), kind));
        // Income and expense are a direction of the movements table; investments are the fund movement types.
        // Internal transfers have no filter that keeps only them, so that row stays inert.
        summaryView.setOnKindChosen(kind -> {
            if (kind == FlowKind.INCOME || kind == FlowKind.EXPENSE) {
                jumpToMovements(filter.toDateRange().from(), filter.toDateRange().to(), kind);
            } else if (kind == FlowKind.INVESTMENT) {
                filter.setMovementExtras(new MovementExtras(
                        Set.of(TransactionType.FUND_DEPOSIT, TransactionType.FUND_WITHDRAWAL), Optional.empty(),
                        Optional.empty(), false, false));
                jumpToMovements(filter.toDateRange().from(), filter.toDateRange().to(), kind);
            }
        });
        activeFilters = new ActiveFiltersController(messages, formats, labels, filter, this::clearScope);

        centerHost.getChildren().add(new EmptyState(messages.get("center.selectHint")));
        Region bar = topBar(demo, stage);
        shell = new AppShell(bar, navigationPanel(), leftRail(), center(), filterPanel.root(), rightRail(),
                importBar.root());
        DropOverlay overlay = new DropOverlay(messages.get("import.dropOverlay"));
        StackPane stack = overlay.over(shell);
        StackPane.setAlignment(toasts, Pos.BOTTOM_RIGHT);
        palette = new CommandPalette(messages.get("palette.prompt"), messages.get("palette.empty"));
        stack.getChildren().addAll(toasts, palette);
        FileDrop.install(stack, overlay, importBar::dropped);
        stack.getStyleClass().add("arqueo-window-root");
        // The window has no native frame: the top bar is its title bar and the root handles drag and resize.
        WindowChrome.install(stage, stack, bar);
        root = stack;
        privacy.attach(stack);
        installLayout(stack);

        combinedMovements.start();
        accountMovements.start();
        balanceChart.start();
        documentsTab.start();
        yearView.start();
        aliasDialog.start();
        linkDialog.start();
        transfersWindow.start();
        summaryView.start();
        auditViews.start();
        inspector.start();
        behaviourView.start();
        recurringView.start();
        profileView.start();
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
        presenters.audit().load(range, scope());
        reloadSummary();
    }

    /**
     * The accounts the filter views are limited to: the selected account, the accounts of the selected institution,
     * or none (every account) when a year or nothing is selected.
     */
    private Set<UUID> scope() {
        return switch (shown) {
            case null -> Set.of();
            case YearNode ignored -> Set.of();
            case InstitutionNode institution -> accountIds(institution);
            case AccountNode account -> Set.of(account.accountId());
        };
    }

    /**
     * Tells the chips strip which account or institution limits the filter views. While the accounts content is on
     * screen the tree itself shows the selection, so no chip is needed.
     */
    private void updateScopeLabel() {
        String text = switch (shown) {
            case null -> null;
            case YearNode ignored -> null;
            case InstitutionNode institution -> messages.get("filters.chip.institution", institution.label());
            case AccountNode account -> messages.get("filters.chip.account", account.label());
        };
        activeFilters.setScope(mode == ViewMode.ACCOUNTS || mode == ViewMode.SETTINGS ? null : text);
        // The movement filters only mean something while a movements table can be on screen.
        boolean movementsPossible = mode == ViewMode.ACCOUNTS;
        movementFilters.root().setVisible(movementsPossible);
        movementFilters.root().setManaged(movementsPossible);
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
        chooser.setInitialFileName(messages.get("export.movements.fileName") + ".csv");
        java.io.File chosen = chooser.showSaveDialog(ownerWindow());
        if (chosen == null) {
            return;
        }
        Path target = chosen.toPath().getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".csv")
                ? chosen.toPath() : chosen.toPath().resolveSibling(chosen.getName() + ".csv");
        CodeMessages codes = new CodeMessages(messages);
        MovementExportMapper mapper = new MovementExportMapper(messages, labels,
                id -> accountLabel(id).orElse(messages.get("transfers.account.unknown")));
        presenters.exportMovements().export(request.get(), target, mapper, new ExportMovementsPresenter.Result() {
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

    private void inspectRow(MovementRowVm row) {
        inspector.inspect(new MovementDetailQuery(row.movementId(), row.accountId(), row.date()));
    }

    /**
     * Cross-filtering: takes the user to the movements of a range, limited to the inflows or the outflows when the
     * kind says so. The range becomes the one of the top bar, and the year of the range is selected in the tree unless
     * what is selected already is of that year.
     */
    private void jumpToMovements(LocalDate from, LocalDate to, FlowKind kind) {
        inspector.hide();
        filter.setCustom(from, to);
        if (shown == null || shown.year() != from.getYear()) {
            navigation.select(new YearNode(from.getYear()));
        }
        viewMenu.select(ViewMode.ACCOUNTS);
        if (shown instanceof AccountNode) {
            accountView.showMovementsTab();
        } else {
            yearView.showMovementsTab();
        }
        MovementDirection direction = kind == FlowKind.INCOME ? MovementDirection.INFLOWS
                : kind == FlowKind.EXPENSE ? MovementDirection.OUTFLOWS : MovementDirection.ALL;
        combinedMovements.applyDirection(direction);
        accountMovements.applyDirection(direction);
    }

    /** Removes the account or institution limit by selecting the year of the current selection. */
    private void clearScope() {
        if (shown != null) {
            navigation.select(new YearNode(shown.year()));
        }
    }

    /** Reloads the views when the selection of the tree changed the accounts they are limited to. */
    private void scopeMayHaveChanged() {
        updateScopeLabel();
        Set<UUID> now = scope();
        if (!now.equals(appliedScope)) {
            appliedScope = now;
            presenters.audit().load(filter.toDateRange(), now);
            reloadSummary();
        }
    }

    /** Shows the state of the data in the health pill and the badge of the Audit view. */
    private void healthChanged(AuditVm report) {
        int alerts = report.alerts();
        showHealth(alerts == 0 ? messages.get("health.ok") : messages.get("health.alerts", alerts),
                alerts == 0 ? Tone.SUCCESS : report.severe() ? Tone.DANGER : Tone.WARNING);
        viewMenu.setBadge(ViewMode.AUDIT, alerts == 0 ? null : String.valueOf(alerts));
        viewMenu.setBadge(ViewMode.DOCUMENTS, String.valueOf(report.documents().size()));
    }

    private void showHealth(String text, Tone tone) {
        Badge badge = new Badge(text, tone);
        badge.setCursor(javafx.scene.Cursor.HAND);
        badge.setOnMouseClicked(event -> viewMenu.select(ViewMode.AUDIT));
        Tooltip.install(badge, new Tooltip(messages.get("health.tooltip")));
        healthPill.getChildren().setAll(badge);
    }

    /** Asks the summary for the currency and range of the global filter; only while it is the one on screen. */
    private void reloadSummary() {
        Currency currency = filter.currencyProperty().get();
        DateRange range = filter.toDateRange();
        if (mode == ViewMode.SUMMARY) {
            summaryView.load(currency, range, scope());
        } else if (mode == ViewMode.BEHAVIOUR) {
            behaviourView.load(currency, range, scope());
        } else if (mode == ViewMode.RECURRING) {
            recurringView.load(currency, range, scope());
        } else if (mode == ViewMode.PROFILE) {
            profileView.load(currency, range, scope());
        }
    }

    /** Swaps the centre between the accounts content and the summary, keeping what the accounts content was. */
    private void modeChosen(ViewMode chosen) {
        if (chosen == null || chosen == mode) {
            return;
        }
        boolean leavingAccounts = mode == ViewMode.ACCOUNTS;
        mode = chosen;
        updateScopeLabel();
        if (mode == ViewMode.ACCOUNTS) {
            centerHost.getChildren().setAll(accountsCenter);
            return;
        }
        if (leavingAccounts) {
            accountsCenter = List.copyOf(centerHost.getChildren());
        }
        centerHost.getChildren().setAll(viewRoot(mode));
        reloadSummary();
    }

    /** The root of a view that obeys the global filter. */
    private Node viewRoot(ViewMode viewMode) {
        return switch (viewMode) {
            case SUMMARY -> summaryView.root();
            case BEHAVIOUR -> behaviourView.root();
            case RECURRING -> recurringView.root();
            case PROFILE -> profileView.root();
            case DOCUMENTS -> auditViews.documentsRoot();
            case RECONCILIATION -> auditViews.reconciliationRoot();
            case AUDIT -> auditViews.auditRoot();
            case SETTINGS -> settingsView.root();
            case ACCOUNTS -> throw new IllegalArgumentException("the accounts content is not a filter view");
        };
    }

    private String viewLabel(ViewMode viewMode) {
        return messages.get(switch (viewMode) {
            case ACCOUNTS -> "view.mode.accounts";
            case SUMMARY -> "view.mode.summary";
            case BEHAVIOUR -> "view.mode.behaviour";
            case RECURRING -> "view.mode.recurring";
            case PROFILE -> "view.mode.profile";
            case DOCUMENTS -> "view.mode.documents";
            case RECONCILIATION -> "view.mode.reconciliation";
            case AUDIT -> "view.mode.audit";
            case SETTINGS -> "view.mode.settings";
        });
    }

    // ------------------------------------------------------------------------ startup check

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
        boolean sameAsShown = node.equals(shown);
        boolean restored = node.equals(restoreTarget);
        restoreTarget = null;
        boolean reload = !sameAsShown && !restored;
        shown = node;
        switch (node) {
            case YearNode year -> {
                centerHost.getChildren().setAll(yearView.root());
                if (reload) {
                    yearView.show(year.year());
                }
                combinedMovements.setAccountChoices(accountChoices(year));
            }
            case InstitutionNode institution -> {
                centerHost.getChildren().setAll(yearView.root());
                if (reload) {
                    yearView.show(institution.year(), institution.institutionCode(), institution.label(),
                            accountIds(institution));
                }
                combinedMovements.setAccountChoices(accountChoices(institution));
            }
            case AccountNode account -> {
                centerHost.getChildren().setAll(accountView.root());
                if (reload) {
                    accountView.show(account);
                } else {
                    accountView.label(account);
                }
            }
        }
        if (mode != ViewMode.ACCOUNTS) {
            // The selection still updates the accounts content, but the centre keeps showing the chosen view.
            accountsCenter = List.copyOf(centerHost.getChildren());
            centerHost.getChildren().setAll(viewRoot(mode));
        }
        scopeMayHaveChanged();
    }

    /** Called with every new navigation: keeps the account choices of the table of the shown year in step. */
    private void navigationLoaded(NavigationVm loaded) {
        CompletableFuture<Void> refreshed = navigationRefresh;
        navigationRefresh = null;
        if (refreshed != null) {
            refreshed.complete(null);
        }
        if (shown != null) {
            combinedMovements.setAccountChoices(accountChoices(shown));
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
        presenters.audit().refresh();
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
    CompletableFuture<ImportBarController.Observed> importAndAwait(List<Path> paths) {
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

    private Set<UUID> accountIds(InstitutionNode institution) {
        return navigation.accountsOf(institution.year(), institution.institutionCode()).stream()
                .map(AccountNode::accountId).collect(Collectors.toSet());
    }

    // ------------------------------------------------------------------------------------ frame

    private Region topBar(boolean demo, Stage stage) {
        Label title = new Label(windowTitle(demo));
        title.getStyleClass().add("uk-app-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button transfers = new Button(messages.get("transfers.action.open"));
        transfers.setOnAction(event -> transfersWindow.open());
        Button classification = new Button(messages.get("classification.action.open"));
        classification.setOnAction(event -> classificationWindow.open());
        Button tax = new Button(messages.get("tax.action.open"));
        tax.setOnAction(event -> taxWindow.open());
        HBox bar = new HBox(12, title, spacer, healthPill, privacy.button(), importBar.toolbarMenu(), transfers, classification, tax,
                new WindowControls(stage, messages.get("window.minimize"), messages.get("window.maximize"),
                        messages.get("window.restore"), messages.get("window.close")));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().addAll("uk-toolbar", "arqueo-top-bar");
        return bar;
    }

    private Region navigationPanel() {
        Label heading = new Label(messages.get("sidebar.title"));
        heading.getStyleClass().addAll("uk-muted", "arqueo-sidebar-title");
        Label viewsHeading = new Label(messages.get("sidebar.views"));
        viewsHeading.getStyleClass().addAll("uk-muted", "arqueo-sidebar-title");
        viewMenu = new NavMenu<>(List.of(ViewMode.values()), this::viewLabel);
        viewMenu.selectedProperty().addListener((observable, previous, chosen) -> modeChosen(chosen));
        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        IconButton fold = new IconButton(Icon.PANEL_LEFT, messages.get("panel.left.collapse"));
        fold.setOnAction(event -> userLeft(false));
        HBox viewsHeader = new HBox(8, viewsHeading, headerSpacer, fold);
        viewsHeader.setAlignment(Pos.CENTER_LEFT);
        VBox nav = new VBox(8, viewsHeader, viewMenu, new Separator(), heading, navigation.root());
        VBox.setVgrow(navigation.root(), Priority.ALWAYS);
        nav.getStyleClass().add("uk-side-panel");
        nav.setMinWidth(200);
        nav.setPrefWidth(272);
        return nav;
    }

    /** What stays at the left edge while the left panel is folded: an unfold button and one icon per view. */
    private Region leftRail() {
        VBox rail = new VBox(4);
        rail.getStyleClass().addAll("uk-rail", "uk-rail-left");
        IconButton unfold = new IconButton(Icon.PANEL_LEFT, messages.get("panel.left.expand"));
        unfold.setOnAction(event -> userLeft(true));
        rail.getChildren().add(unfold);
        java.util.Map<ViewMode, IconButton> buttons = new java.util.EnumMap<>(ViewMode.class);
        for (ViewMode viewMode : ViewMode.values()) {
            IconButton button = new IconButton(iconOf(viewMode), viewLabel(viewMode));
            button.setOnAction(event -> viewMenu.select(viewMode));
            buttons.put(viewMode, button);
            rail.getChildren().add(button);
        }
        viewMenu.selectedProperty().addListener((observable, previous, chosen) ->
                buttons.forEach((viewMode, button) -> button.setActive(viewMode == chosen)));
        buttons.forEach((viewMode, button) -> button.setActive(viewMode == viewMenu.getSelected()));
        rail.setMinWidth(RAIL_WIDTH);
        rail.setPrefWidth(RAIL_WIDTH);
        rail.setMaxWidth(RAIL_WIDTH);
        return rail;
    }

    /** What stays at the right edge while the filters panel is folded: an unfold button with the filter count. */
    private Region rightRail() {
        IconButton unfold = new IconButton(Icon.FILTERS, messages.get("panel.right.expand"));
        unfold.setOnAction(event -> userRight(true));
        Label badge = new Label();
        badge.getStyleClass().add("uk-rail-badge");
        badge.setMouseTransparent(true);
        StackPane.setAlignment(badge, Pos.TOP_RIGHT);
        activeFilters.countProperty().addListener((observable, previous, count) -> showCount(badge, count.intValue()));
        showCount(badge, activeFilters.countProperty().get());
        VBox rail = new VBox(4, new StackPane(unfold, badge));
        rail.getStyleClass().addAll("uk-rail", "uk-rail-right");
        rail.setMinWidth(RAIL_WIDTH);
        rail.setPrefWidth(RAIL_WIDTH);
        rail.setMaxWidth(RAIL_WIDTH);
        return rail;
    }

    private static void showCount(Label badge, int count) {
        badge.setText(String.valueOf(count));
        badge.setVisible(count > 0);
        badge.setManaged(count > 0);
    }

    private static Icon iconOf(ViewMode viewMode) {
        return switch (viewMode) {
            case ACCOUNTS -> Icon.ACCOUNTS;
            case SUMMARY -> Icon.SUMMARY;
            case BEHAVIOUR -> Icon.BEHAVIOUR;
            case RECURRING -> Icon.RECURRING;
            case PROFILE -> Icon.PROFILE;
            case DOCUMENTS -> Icon.DOCUMENTS;
            case RECONCILIATION -> Icon.RECONCILIATION;
            case AUDIT -> Icon.AUDIT;
            case SETTINGS -> Icon.SETTINGS;
        };
    }

    /**
     * Restores which side panels were open, saves every choice the user makes, adds the keyboard shortcuts (Ctrl+B for
     * the left panel, Ctrl+Shift+B for the right one) and folds the filters panel by itself while the window is narrow.
     */
    private void installLayout(StackPane stack) {
        shell.leftExpandedProperty().set(layout.leftExpanded().orElse(true));
        shell.rightExpandedProperty().set(layout.rightExpanded().orElse(true));
        stack.sceneProperty().addListener((observable, previous, scene) -> {
            if (scene != null) {
                scene.getAccelerators().put(new KeyCodeCombination(KeyCode.K, KeyCombination.CONTROL_DOWN),
                        this::openPalette);
                scene.getAccelerators().put(new KeyCodeCombination(KeyCode.B, KeyCombination.CONTROL_DOWN),
                        () -> userLeft(!shell.leftExpandedProperty().get()));
                scene.getAccelerators().put(
                        new KeyCodeCombination(KeyCode.B, KeyCombination.CONTROL_DOWN, KeyCombination.SHIFT_DOWN),
                        () -> userRight(!shell.rightExpandedProperty().get()));
            }
        });
        stack.widthProperty().addListener((observable, previous, width) -> {
            double now = width.doubleValue();
            if (now <= 0) {
                return;
            }
            // The window folds and unfolds the filters panel by itself; this is never saved as the user's choice.
            if (now < NARROW_WIDTH && shell.rightExpandedProperty().get()) {
                autoCollapsedRight = true;
                shell.rightExpandedProperty().set(false);
            } else if (now >= NARROW_WIDTH && autoCollapsedRight) {
                autoCollapsedRight = false;
                shell.rightExpandedProperty().set(true);
            }
        });
    }

    /** The user folds or unfolds the left panel: the choice is kept for the next start. */
    private void userLeft(boolean open) {
        shell.leftExpandedProperty().set(open);
        layout.saveLeftExpanded(open);
    }

    /** The user folds or unfolds the filters panel: the choice is kept, and a narrow window stops overriding it. */
    private void userRight(boolean open) {
        autoCollapsedRight = false;
        shell.rightExpandedProperty().set(open);
        layout.saveRightExpanded(open);
    }

    /** Opens the command palette (Ctrl+K) with everything the window can do right now. */
    private void openPalette() {
        String views = messages.get("palette.group.view");
        String actions = messages.get("palette.group.action");
        String themes = messages.get("palette.group.theme");
        List<CommandPalette.Command> commands = new ArrayList<>();
        for (ViewMode viewMode : ViewMode.values()) {
            commands.add(new CommandPalette.Command(views, viewLabel(viewMode), () -> viewMenu.select(viewMode)));
        }
        commands.add(new CommandPalette.Command(actions, messages.get("palette.privacy"),
                () -> privacy.enabledProperty().set(!privacy.enabledProperty().get())));
        commands.add(new CommandPalette.Command(actions, messages.get("palette.panel.left"),
                () -> userLeft(!shell.leftExpandedProperty().get())));
        commands.add(new CommandPalette.Command(actions, messages.get("palette.panel.right"),
                () -> userRight(!shell.rightExpandedProperty().get())));
        commands.add(new CommandPalette.Command(actions, messages.get("transfers.action.open"), transfersWindow::open));
        commands.add(new CommandPalette.Command(actions, messages.get("classification.action.open"),
                classificationWindow::open));
        commands.add(new CommandPalette.Command(actions, messages.get("tax.action.open"), taxWindow::open));
        commands.add(new CommandPalette.Command(actions, messages.get("palette.import.files"), importBar::chooseFiles));
        commands.add(new CommandPalette.Command(actions, messages.get("palette.import.folder"),
                importBar::chooseFolder));
        commands.add(new CommandPalette.Command(actions, messages.get("filters.chip.clearAll"),
                activeFilters::clearAll));
        if (mode == ViewMode.ACCOUNTS && shown != null) {
            commands.add(new CommandPalette.Command(actions, messages.get("export.csv"), () -> exportMovements(
                    shown instanceof AccountNode ? presenters.accountMovements() : presenters.combinedMovements())));
        }
        commands.add(new CommandPalette.Command(actions, messages.get("palette.print"), this::printView));
        for (ThemeVariant variant : ThemeVariant.values()) {
            commands.add(new CommandPalette.Command(themes, themeName(variant), () -> {
                ThemeManager.instance().select(variant);
                new ThemePreference().save(variant);
                toasts.show(messages.get("palette.theme.done", themeName(variant)), Tone.SUCCESS);
            }));
        }
        palette.open(commands);
    }

    private String themeName(ThemeVariant variant) {
        return messages.get(switch (variant) {
            case ROSE_PINE -> "theme.rosePine";
            case ROSE_PINE_MOON -> "theme.rosePineMoon";
            case ROSE_PINE_DAWN -> "theme.rosePineDawn";
        });
    }

    /**
     * Prints what the centre shows, scaled to fit one page. The system print dialog is used, so a PDF printer
     * ("Microsoft Print to PDF" on Windows) gives a PDF. A scrolled view prints the part that is on screen.
     */
    private void printView() {
        Node content = mode == ViewMode.ACCOUNTS ? centerHost : viewRoot(mode);
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            toasts.show(messages.get("print.noPrinter"), Tone.WARNING);
            return;
        }
        if (!job.showPrintDialog(ownerWindow())) {
            return;
        }
        PageLayout page = job.getJobSettings().getPageLayout();
        double width = content.getLayoutBounds().getWidth();
        double height = content.getLayoutBounds().getHeight();
        double factor = width <= 0 || height <= 0 ? 1
                : Math.min(1, Math.min(page.getPrintableWidth() / width, page.getPrintableHeight() / height));
        Scale scale = new Scale(factor, factor);
        content.getTransforms().add(scale);
        try {
            if (job.printPage(content)) {
                job.endJob();
                toasts.show(messages.get("print.done"), Tone.SUCCESS);
            } else {
                job.cancelJob();
                toasts.show(messages.get("print.failed"), Tone.DANGER);
            }
        } finally {
            content.getTransforms().remove(scale);
        }
    }

    /** Removes every filter: the range, the search text and the account limit. */
    private void clearAllFilters() {
        activeFilters.clearAll();
    }

    private Region center() {
        Label dropHint = new Label(messages.get("import.dropHint"));
        dropHint.getStyleClass().add("uk-hint-box");
        dropHint.setMaxWidth(Double.MAX_VALUE);
        dropHint.setAlignment(Pos.CENTER);

        // The inspector slides over the right side of the centre.
        StackPane centerStack = new StackPane(centerHost, inspector.root());
        StackPane.setAlignment(inspector.root(), Pos.CENTER_RIGHT);
        VBox box = new VBox(8, dropHint, activeFilters.root(), centerStack);
        box.setPadding(new Insets(12, 0, 0, 0));
        VBox.setVgrow(centerStack, Priority.ALWAYS);
        return box;
    }
}
