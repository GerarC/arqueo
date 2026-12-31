package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.workbench.controller;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.utils.constants.CashFlowConstants.CASH_FLOW_TYPES;
import javafx.scene.layout.Region;
import static io.github.gerarc.arqueo.domain.coverage.utils.constants.YearConstants.ALL_YEARS;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller.component.AccountFiguresLine;
import io.github.gerarc.arqueo.domain.analytics.api.GetAccountFiguresServicePort;
import java.time.LocalDate;
import io.github.gerarc.arqueo.domain.movement.model.CategorySelection;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.movement.model.MovementDetailQuery;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller.AccountAliasController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller.AccountLinkController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller.AccountViewController;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.mapper.AccountLabelMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.AccountRef;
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
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiScope;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiSidePanel;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModule;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiWorkbench;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UserPluginServices;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.utils.constants.UiViewIds;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.workbench.model.WorkbenchState;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.workbench.presenter.WorkbenchPresenters;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.workbench.utils.CrossFilter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.workbench.utils.ViewScope;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.uikit.component.organism.model.Command;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Currency;
import java.util.LinkedHashMap;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.control.Button;
import io.github.gerarc.arqueo.uikit.util.node.Nodes;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.nio.file.Path;

/**
 * The accounts workbench of one window: the navigation tree, the filters and the active-filter chips, the year overview,
 * the account view, the movements tables, the inspector and the scope of every view. It contributes the accounts view and
 * fills the side panels and the area above the centre; the window only lays them out.
 */
public final class WorkbenchUiModule implements UiModule, UiWorkbench {

    private final GetAccountFiguresServicePort accountFigures;
    private final UiContext ui;
    private final Messages messages;
    private final EnumLabels labels;
    private final SelectionState selection;
    private final DashboardFilter filter;
    private final WorkbenchPresenters presenters;
    private final UserPluginServices plugins;
    private final FilterPanelController filterPanel;
    private final MovementFiltersController movementFilters;
    private final ViewScope scope;
    private final CrossFilter crossFilter;
    private final StackPane accountsHost = new StackPane();
    private final NavigationController navigation;
    private final YearOverviewController yearView;
    private final AccountViewController accountView;
    private final MovementsController combinedMovements;
    private final MovementsController accountMovements;
    private final BalanceChartController balanceChart;
    private final DocumentsController documentsTab;
    private final AccountAliasController aliasDialog;
    private final AccountLinkController linkDialog;
    private final MovementInspectorController inspector;
    private final ActiveFiltersController activeFilters;
    private final Label viewing = new Label();
    private final Button back = new Button();
    private String cameFrom;
    private final DisplayFormats formats;
    private CompletableFuture<Void> navigationRefresh;
    private NavNode restoreTarget;

    public WorkbenchUiModule(GetAccountFiguresServicePort accountFigures, UiContext ui) {
        this.accountFigures = accountFigures;
        this.ui = ui;
        this.messages = ui.messages();
        this.labels = ui.labels();
        WorkbenchState state = ui.host().service(WorkbenchState.class);
        this.selection = state.selection();
        this.filter = state.filter();
        this.presenters = state.presenters();
        this.plugins = ui.host().service(UserPluginServices.class);
        this.restoreTarget = selection.selected();
        this.formats = ui.formats();

        CodeMessages codes = new CodeMessages(messages);
        AccountLabelMapper accountLabels = new AccountLabelMapper(messages, labels);
        CategoryNames categoryNames = ui.categoryNames();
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
                ui.host()::owner, this::aliasChanged);
        linkDialog = new AccountLinkController(messages, presenters.link(), this::allAccounts,
                ui.host()::owner, this::aliasChanged);
        balanceChart = new BalanceChartController(messages, formats, new BalanceMapper(messages, formats),
                presenters.balance());
        documentsTab = new DocumentsController(messages, new DocumentsMapper(messages, formats, labels),
                presenters.documents());
        accountView = new AccountViewController(messages, accountMovements, documentsTab, balanceChart, selection,
                aliasDialog::rename, linkDialog::link, this::label, new AccountFiguresLine(ui, accountFigures));
        navigation = new NavigationController(messages, new NavigationMapper(messages, labels, accountLabels),
                presenters.listYears(), selection, this::selected, aliasDialog::rename, this::navigationLoaded);
        movementFilters = new MovementFiltersController(messages, labels, categoryNames, filter);
        filterPanel = new FilterPanelController(messages, filter, ui.host()::foldRightPanel,
                this::clearAllFilters, movementFilters.root());
        inspector = new MovementInspectorController(messages,
                new MovementDetailMapper(messages, formats, labels, this::label, categoryNames::text),
                presenters.movementDetail(), ui.host()::classify);
        combinedMovements.setOnRowChosen(this::inspectRow);
        accountMovements.setOnRowChosen(this::inspectRow);
        combinedMovements.setOnExport(() -> exportMovements(presenters.combinedMovements()));
        accountMovements.setOnExport(() -> exportMovements(presenters.accountMovements()));
        activeFilters = new ActiveFiltersController(messages, formats, labels, categoryNames, filter, this::clearScope);
        accountsHost.getChildren().add(new EmptyState(messages.get("center.selectHint")));
        scope = new ViewScope(messages, navigation, activeFilters, movementFilters, ui.host()::viewId,
                accounts -> publishScope());
        crossFilter = new CrossFilter(inspector, filter, scope, navigation, ui.host()::showView, accountView, yearView,
                combinedMovements, accountMovements);
    }

    // ---------------------------------------------------------------------------------------------- slots

    @Override
    public List<UiViewSlot> views() {
        return List.of(new UiViewSlot(UiViewIds.ACCOUNTS, messages.get("view.mode.accounts"), Icon.ACCOUNTS, 0,
                () -> accountsHost));
    }

    @Override
    public Optional<Node> sidebar() {
        Label heading = new MutedLabel(messages.get("sidebar.title"));
        heading.getStyleClass().add("arqueo-sidebar-title");
        VBox box = new VBox(8, heading, navigation.root());
        VBox.setVgrow(navigation.root(), Priority.ALWAYS);
        VBox.setVgrow(box, Priority.ALWAYS);
        return Optional.of(box);
    }

    @Override
    public Optional<UiSidePanel> rightPanel() {
        return Optional.of(new UiSidePanel(filterPanel.root(), activeFilters.countProperty()));
    }

    @Override
    public Optional<Node> workspaceHeader() {
        viewing.getStyleClass().add("uk-card-title");
        viewing.setWrapText(true);
        viewing.setMinWidth(0);
        viewing.setMinHeight(Region.USE_PREF_SIZE);
        back.setOnAction(event -> goBack());
        back.setText(messages.get("viewing.back"));
        Nodes.show(back, false);
        return Optional.of(new VBox(4, back, viewing, activeFilters.root()));
    }

    @Override
    public Optional<Node> overlay() {
        return Optional.of(inspector.root());
    }

    @Override
    public List<Command> commands() {
        String actions = messages.get("palette.group.action");
        List<Command> commands = new ArrayList<>();
        commands.add(new Command(actions, messages.get("filters.chip.clearAll"), activeFilters::clearAll));
        movementsExport().ifPresent(export -> commands.add(new Command(actions, messages.get("export.csv"), export)));
        commands.add(new Command(actions, messages.get("palette.suggestAliases"), this::suggestAliases));
        return commands;
    }

    @Override
    public void start() {
        combinedMovements.start();
        accountMovements.start();
        balanceChart.start();
        documentsTab.start();
        yearView.start();
        aliasDialog.start();
        linkDialog.start();
        inspector.start();
    }

    /** Every module started: the views get the filter now and on every change, and the tree shows its selection. */
    @Override
    public void ready() {
        applyFilter();
        filter.addChangeListener(this::applyFilter);
        filter.addChangeListener(this::updateViewing);
        updateViewing();
        navigation.start();
    }

    @Override
    public void viewShown(String viewId) {
        scope.updateLabel();
        updateViewing();
        if (!UiViewIds.ACCOUNTS.equals(viewId)) {
            cameFrom = null;
        }
        Nodes.show(back, cameFrom != null);
    }

    /** After an import: reloads the navigation and the data of what is selected (it may have new statements). */
    @Override
    public void refresh() {
        navigationRefresh = new CompletableFuture<>();
        navigation.load();
        refreshCurrencies();
        NavNode shown = scope.shown();
        if (shown instanceof YearNode || shown instanceof InstitutionNode) {
            yearView.reload();
            presenters.combinedMovements().refresh();
        } else if (shown instanceof AccountNode) {
            presenters.accountMovements().refresh();
            accountView.reload();
        }
    }

    // ---------------------------------------------------------------------------------- UiWorkbench

    @Override
    public void loadNavigation() {
        navigation.load();
        refreshCurrencies();
    }

    @Override
    public Optional<String> accountLabel(UUID accountId) {
        return label(accountId);
    }

    @Override
    public void drillDownCategory(Optional<UUID> category, DateRange range) {
        rememberOrigin();
        // Movements are shown one year at a time: a longer period opens its latest year.
        LocalDate today = LocalDate.now();
        LocalDate to = range.to().isAfter(today) ? today : range.to();
        LocalDate yearStart = to.withDayOfYear(1);
        LocalDate from = range.from().isBefore(yearStart) ? yearStart : range.from();
        filter.setMovementExtras(new MovementExtras(Set.of(), Optional.empty(), Optional.empty(), true, false,
                Optional.of(new CategorySelection(category))));
        crossFilter.toMovements(from, to, FlowKind.EXPENSE);
    }

    @Override
    public void drillDownSeries(String description, Optional<UUID> category, FlowKind kind) {
        rememberOrigin();
        DateRange range = filter.toDateRange();
        filter.setMovementExtras(new MovementExtras(Set.of(), Optional.empty(), Optional.empty(), true, false,
                Optional.of(new CategorySelection(category))));
        filter.textProperty().set(description);
        crossFilter.toMovements(range.from(), range.to(), kind);
    }

    /** Keeps the view a figure was opened from, to offer the way back. */
    private void rememberOrigin() {
        String view = ui.host().viewId();
        if (!UiViewIds.ACCOUNTS.equals(view)) {
            cameFrom = view;
        }
    }

    private void goBack() {
        String view = cameFrom;
        cameFrom = null;
        filter.textProperty().set("");
        filter.setMovementExtras(new MovementExtras(Set.of(), Optional.empty(), Optional.empty(), false, false,
                Optional.empty()));
        ui.host().showView(view);
    }

    @Override
    public void drillDownDates(DateRange range) {
        rememberOrigin();
        crossFilter.toMovements(range.from(), range.to(), null);
    }

    @Override
    public void inspect(UUID movementId, UUID accountId, java.time.LocalDate date) {
        inspector.inspect(new MovementDetailQuery(movementId, accountId, date));
    }

    public void drillDown(java.time.YearMonth month, FlowKind kind) {
        rememberOrigin();
        showOnly(kind);
        crossFilter.toMovements(month.atDay(1), month.atEndOfMonth(), kind);
    }

    @Override
    public void drillDown(FlowKind kind) {
        rememberOrigin();
        // There is no list for internal transfers: their pairs have a window of their own.
        if (kind != FlowKind.INTERNAL) {
            showOnly(kind);
            crossFilter.toMovements(filter.toDateRange().from(), filter.toDateRange().to(), kind);
        }
    }

    /** Narrows the list to what the figure adds up: income and spending leave the internal transfers out. */
    private void showOnly(FlowKind kind) {
        boolean cashFlow = kind == FlowKind.INCOME || kind == FlowKind.EXPENSE;
        Set<TransactionType> types = kind == FlowKind.INVESTMENT
                ? Set.of(TransactionType.FUND_DEPOSIT, TransactionType.FUND_WITHDRAWAL)
                : cashFlow ? CASH_FLOW_TYPES : Set.of();
        filter.setMovementExtras(new MovementExtras(types, Optional.empty(), Optional.empty(), cashFlow, false));
    }

    @Override
    public void showAll() {
        navigation.select(new YearNode(ALL_YEARS));
        filter.select(RangeKind.ALL);
    }

    @Override
    public void dataChanged() {
        applyFilter();
    }

    // ------------------------------------------------------------------------------ developer tools

    /** Completes when the navigation refresh that followed the last import is over. */
    public CompletableFuture<Void> navigationRefreshed() {
        return navigationRefresh == null ? CompletableFuture.completedFuture(null) : navigationRefresh;
    }

    /** Developer screenshots: opens the inspector on the first movement of the account in view. */
    public void selectFirstMovement() {
        accountMovements.selectFirstRow();
    }

    public CompletableFuture<Void> navigationLoaded() {
        return navigation.loaded();
    }

    public void clearAllFilters() {
        activeFilters.clearAll();
    }

    public Optional<YearNode> firstYear() {
        return navigation.firstYear();
    }

    public Optional<InstitutionNode> firstInstitution(int year) {
        return navigation.firstInstitution(year);
    }

    public Optional<AccountNode> firstAccount(int year, String institutionCode) {
        return navigation.firstAccount(year, institutionCode);
    }

    /** Selects the year and completes when its overview and combined table have answered. */
    public CompletableFuture<Void> selectAndAwait(YearNode year) {
        CompletableFuture<Void> answered = yearView.expectResult();
        navigation.select(year);
        return answered;
    }

    /** Selects the institution and completes when its filtered overview and combined table have answered. */
    public CompletableFuture<Void> selectAndAwait(InstitutionNode institution) {
        CompletableFuture<Void> answered = yearView.expectResult();
        navigation.select(institution);
        return answered;
    }

    /** Selects the account and completes when its movements have answered. */
    public CompletableFuture<Void> selectAndAwait(AccountNode account) {
        CompletableFuture<Void> answered = accountMovements.expectResult();
        navigation.select(account);
        return answered;
    }

    /** Opens the Documents and the Balance chart tab of the selected account and completes when both answered. */
    public CompletableFuture<Void> checkAccountTabs() {
        return accountView.checkDocuments()
                .thenComposeAsync(ignored -> accountView.checkBalance(), javafx.application.Platform::runLater);
    }

    // -------------------------------------------------------------------------------------- the rest

    private void publishScope() {
        ui.host().scopeChanged(new UiScope(filter.currencyProperty().get(), filter.toDateRange(), scope.accounts()));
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
        publishScope();
    }

    /**
     * Exports what a movements table shows to a CSV file the user chooses. The file holds every movement the filters
     * keep (not only the rows the table loads), with the headers in the language of the window.
     */
    private void exportMovements(QueryMovementsPresenter source) {
        Optional<QueryMovementsPresenter.ExportRequest> request = source.exportRequest();
        if (request.isEmpty()) {
            ui.host().toast(messages.get("export.nothing"), Tone.WARNING);
            return;
        }
        FileChooser chooser = new FileChooser();
        chooser.setTitle(messages.get("export.chooser.title"));
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(messages.get("export.chooser.csv"), "*.csv"));
        plugins.pluginExporters().forEach(exporter -> chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(exporter.label(), "*." + exporter.extension())));
        chooser.setInitialFileName(messages.get("export.movements.fileName"));
        java.io.File chosen = chooser.showSaveDialog(ui.host().owner());
        if (chosen == null) {
            return;
        }
        // The format is the one of the filter the user picked, unless the name already ends with a known extension.
        String chosenExtension = chooser.getSelectedExtensionFilter() == null ? "csv"
                : chooser.getSelectedExtensionFilter().getExtensions().getFirst().substring(2);
        String lowerName = chosen.getName().toLowerCase(java.util.Locale.ROOT);
        Path target = lowerName.endsWith("." + chosenExtension) || lowerName.endsWith(".csv")
                || plugins.pluginExporters().stream().anyMatch(e -> lowerName.endsWith("." + e.extension()))
                ? chosen.toPath() : chosen.toPath().resolveSibling(chosen.getName() + "." + chosenExtension);
        CodeMessages codes = new CodeMessages(messages);
        MovementExportMapper mapper = new MovementExportMapper(messages, labels,
                id -> accountLabel(id).orElse(messages.get("transfers.account.unknown")));
        presenters.exportMovements().export(request.get(), target, mapper, new Result() {
            @Override
            public void exported(Path file, int rows) {
                ui.host().toast(messages.get("export.done", rows, file.getFileName().toString()), Tone.SUCCESS);
            }

            @Override
            public void failed(ErrorVm error) {
                ui.host().toast(messages.get("export.failed", codes.describe(error.code(), error.params())),
                        Tone.DANGER);
            }
        });
    }

    private void inspectRow(MovementRowVm row) {
        inspector.inspect(new MovementDetailQuery(row.movementId(), row.accountId(), row.date()));
    }

    /** Removes the account or institution limit by selecting the year of the current selection. */
    private void clearScope() {
        scope.clear();
    }

    private void selected(NavNode node) {
        boolean sameAsShown = node.equals(scope.shown());
        boolean restored = node.equals(restoreTarget);
        restoreTarget = null;
        boolean reload = !sameAsShown && !restored;
        scope.show(node);
        updateViewing();
        if (reload) {
            followTreeRange(node.year());
        }
        switch (node) {
            case YearNode year -> {
                accountsHost.getChildren().setAll(yearView.root());
                if (reload) {
                    yearView.show(year.year());
                }
                combinedMovements.setAccountChoices(accountChoices(year));
            }
            case InstitutionNode institution -> {
                accountsHost.getChildren().setAll(yearView.root());
                if (reload) {
                    yearView.show(institution.year(), institution.institutionCode(), institution.label(),
                            scope.accountIds(institution));
                }
                combinedMovements.setAccountChoices(accountChoices(institution));
            }
            case AccountNode account -> {
                accountsHost.getChildren().setAll(accountView.root());
                if (reload) {
                    accountView.show(account);
                } else {
                    accountView.label(account);
                }
            }
        }
        scope.mayHaveChanged();
    }

    private void updateViewing() {
        DateRange range = filter.toDateRange();
        String period = filter.rangeKindProperty().get() == RangeKind.ALL ? messages.get("viewing.history")
                : formats.date(range.from()) + " - " + formats.date(range.to());
        viewing.setText(messages.get("viewing.label", scope.describe(), period));
    }

    /** The tree sets the period: a year is that year (up to today for the current one), "all" is the whole history. */
    private void followTreeRange(int year) {
        int current = LocalDate.now().getYear();
        if (year == ALL_YEARS) {
            filter.select(RangeKind.ALL);
        } else if (year == current) {
            filter.select(RangeKind.YEAR_TO_DATE);
        } else {
            filter.setCustom(LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));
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

    private void openAccount(int year, UUID accountId) {
        navigation.select(NavigationController.accountKey(year, accountId));
    }

    private List<AccountNode> allAccounts() {
        return navigation.allAccounts();
    }

    /** The name an account is shown with, when it is in the navigation. */
    private Optional<String> label(UUID accountId) {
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

    /** Names every account that has no alias after its institution, kind and last digits. */
    private void suggestAliases() {
        List<AccountNode> distinct = new ArrayList<>(navigation.allAccounts().stream()
                .collect(Collectors.toMap(AccountNode::accountId, account -> account, (first, second) -> first,
                        LinkedHashMap::new))
                .values());
        int named = aliasDialog.suggestMissing(distinct);
        ui.host().toast(named == 0 ? messages.get("alias.suggest.none") : messages.get("alias.suggest.done", named),
                named == 0 ? Tone.WARNING : Tone.SUCCESS);
    }

    /** The export of the movements on screen, when the accounts content is the one showing. */
    private Optional<Runnable> movementsExport() {
        NavNode shown = scope.shown();
        if (!UiViewIds.ACCOUNTS.equals(ui.host().viewId()) || shown == null) {
            return Optional.empty();
        }
        return Optional.of(() -> exportMovements(
                shown instanceof AccountNode ? presenters.accountMovements() : presenters.combinedMovements()));
    }
}
