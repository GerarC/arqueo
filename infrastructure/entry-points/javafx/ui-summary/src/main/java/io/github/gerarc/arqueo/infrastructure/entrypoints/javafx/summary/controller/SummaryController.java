package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.controller;

import io.github.gerarc.arqueo.uikit.component.atom.ConclusionLabel;
import java.util.List;
import javafx.scene.layout.VBox;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.controller.component.BankCostTable;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel.BankCostVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.BankCostsView;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.component.template.ReportPage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.controller.component.FlowCharts;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.controller.component.KpiRow;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.controller.component.RankingTables;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.mapper.SummaryMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.RankedVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.presenter.GetSummaryReportPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel.SummaryVm;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.molecule.ResponsiveGrid;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;

import java.time.YearMonth;
import java.util.Currency;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.utils.constants.SummaryControllerConstants.CARD_COLUMNS;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.utils.constants.SummaryControllerConstants.CARD_MIN_WIDTH;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.utils.constants.SummaryControllerConstants.GAP;

/**
 * The summary view of one currency and range: key figures, charts and ranking tables. It only connects the
 * {@link GetSummaryReportPresenter} to the pieces that draw each part (see the {@code component} package); the
 * clicks on charts and tables are passed on to the window through the handlers.
 */
public final class SummaryController implements View, BankCostsView {

    private final Messages messages;
    private final DisplayFormats formats;
    private final CodeMessages codes;
    private final SummaryMapper mapper;
    private final GetSummaryReportPresenter presenter;
    private final ReportPage page = new ReportPage();
    private final KpiRow kpis;
    private final FlowCharts charts;
    private final RankingTables tables;
    private final BankCostTable costTable;
    /** Stays at the end of the page; filled and emptied on its own, since it is read apart from the summary. */
    private final VBox costs = new VBox();
    private Consumer<RankedVm> onMovementChosen = ignored -> { };
    private BiConsumer<YearMonth, FlowKind> onMonthChosen = (month, kind) -> { };
    private Consumer<FlowKind> onKindChosen = ignored -> { };
    private Runnable onAccounts = () -> { };

    public SummaryController(Messages messages, DisplayFormats formats, SummaryMapper mapper,
            GetSummaryReportPresenter presenter) {
        this.messages = messages;
        this.formats = formats;
        this.codes = new CodeMessages(messages);
        this.mapper = mapper;
        this.presenter = presenter;
        MoneyFormat money = new MoneyFormat(formats);
        // The handlers can be set after construction, so the pieces call through to the current one.
        this.kpis = new KpiRow(messages, formats, money, kind -> onKindChosen.accept(kind), () -> onAccounts.run());
        this.charts = new FlowCharts(messages, formats, money, (month, kind) -> onMonthChosen.accept(month, kind));
        this.tables = new RankingTables(messages, money, row -> onMovementChosen.accept(row),
                kind -> onKindChosen.accept(kind));
        this.costTable = new BankCostTable(messages);
        page.showPlaceholder(new EmptyState(messages.get("summary.noCurrency")));
    }

    @Override
    public void showCosts(List<BankCostVm> rows) {
        costs.getChildren().setAll(rows.isEmpty() ? List.of() : List.of(costTable.build(rows)));
    }

    public ScrollPane root() {
        return page.root();
    }

    /** What happens when the user chooses a movement of a top list (the window opens the inspector). */
    public void setOnMovementChosen(Consumer<RankedVm> handler) {
        this.onMovementChosen = handler;
    }

    /**
     * What happens when the user clicks a bar of the monthly chart: the month and the kind of bar (income, expense
     * or net; null for net).
     */
    public void setOnMonthChosen(BiConsumer<YearMonth, FlowKind> handler) {
        this.onMonthChosen = handler;
    }

    /** What happens when the user chooses a row of the volume by kind table. */
    public void setOnAccountsChosen(Runnable handler) {
        this.onAccounts = handler;
    }

    public void setOnKindChosen(Consumer<FlowKind> handler) {
        this.onKindChosen = handler;
    }

    /** Connects to the presenter and shows its last answer again. */
    public void start() {
        presenter.attach(this, mapper);
    }

    /** Loads the summary of the currency (null: none chosen) and range. */
    public void load(Currency currency, DateRange range, Set<UUID> accounts) {
        presenter.load(currency, range, accounts);
    }

    private String conclusion(SummaryVm summary) {
        MoneyFormat money = new MoneyFormat(formats);
        Currency currency = summary.currency();
        return summary.net().signum() >= 0
                ? messages.get("summary.conclusion.kept", money.format(summary.net(), currency),
                        money.format(summary.income(), currency))
                : messages.get("summary.conclusion.over", money.format(summary.net().negate(), currency),
                        money.format(summary.income(), currency));
    }

    @Override
    public void showLoading() {
        page.showLoading(messages.get("app.loading"));
    }

    @Override
    public void showNoCurrency() {
        page.showPlaceholder(new EmptyState(messages.get("summary.noCurrency")));
    }

    @Override
    public void showError(ErrorVm error) {
        String text = codes.describe(error.code(), error.params());
        page.showError(messages.get("summary.loadError", text));
    }

    @Override
    public void showSummary(SummaryVm summary) {
        page.ready();
        if (summary.empty()) {
            page.content().getChildren().setAll(new EmptyState(messages.get("summary.empty")), costs);
            return;
        }
        Currency currency = summary.currency();
        ResponsiveGrid panels = new ResponsiveGrid(CARD_MIN_WIDTH, GAP);
        panels.maxColumnsProperty().set(CARD_COLUMNS);
        panels.getChildren().addAll(
                new Card(messages.get("summary.card.monthly"), charts.monthly(summary, currency)),
                new Card(messages.get("summary.card.daily"), charts.daily(summary, currency)),
                new Card(messages.get("summary.card.positions"), charts.positions(summary, currency)),
                new Card(messages.get("summary.card.kinds"), tables.kinds(summary, currency)),
                new Card(messages.get("summary.card.outflows"), tables.ranked(summary.outflows(), currency)),
                new Card(messages.get("summary.card.inflows"), tables.ranked(summary.inflows(), currency)));
        Label note = new MutedLabel(messages.get("summary.note"));
        note.setWrapText(true);
        page.content().getChildren().setAll(new ConclusionLabel(conclusion(summary)), kpis.build(summary), panels,
                note, costs);
    }
}
