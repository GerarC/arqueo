package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.controller;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.utils.constants.SummaryControllerConstants.CHART_HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.utils.constants.SummaryControllerConstants.GAP;

import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.mapper.SummaryMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.InsightsVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.KindVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.RankedVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.presenter.GetSummaryReportPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.viewmodel.SummaryVm;
import io.github.gerarc.arqueo.uikit.component.atom.AmountLabel;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.molecule.ResponsiveGrid;
import io.github.gerarc.arqueo.uikit.component.organism.BarChartView;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.component.organism.LineChartView;
import io.github.gerarc.arqueo.uikit.component.organism.model.Bar;
import io.github.gerarc.arqueo.uikit.component.organism.model.BarChartViewSeries;
import io.github.gerarc.arqueo.uikit.component.organism.model.LineChartViewSeries;
import io.github.gerarc.arqueo.uikit.component.organism.model.Point;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;

/**
 * The summary view: KPI cards, charts and top lists of one currency and range. Its root is a scroll pane; the logic
 * lives in the {@link GetSummaryReportPresenter}.
 */
public final class SummaryController implements View {

    private final Messages messages;
    private final CodeMessages codes;
    private final DisplayFormats formats;
    private final SummaryMapper mapper;
    private final GetSummaryReportPresenter presenter;
    private final VBox notice = new VBox(6);
    private final Label loading = new Label();
    private final VBox content = new VBox(GAP);
    private final ScrollPane root;
    private java.util.function.Consumer<RankedVm> onMovementChosen = ignored -> { };
    private java.util.function.BiConsumer<java.time.YearMonth, FlowKind> onMonthChosen = (month, kind) -> { };
    private java.util.function.Consumer<FlowKind> onKindChosen = ignored -> { };

    public SummaryController(Messages messages, DisplayFormats formats, SummaryMapper mapper,
            GetSummaryReportPresenter presenter) {
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        this.formats = formats;
        this.mapper = mapper;
        this.presenter = presenter;
        loading.getStyleClass().add("uk-muted");
        VBox column = new VBox(GAP, notice, loading, content);
        column.getStyleClass().add("arqueo-summary-content");
        root = new ScrollPane(column);
        root.setFitToWidth(true);
        root.getStyleClass().add("arqueo-summary");
        content.getChildren().setAll(new EmptyState(messages.get("summary.noCurrency")));
    }

    public ScrollPane root() {
        return root;
    }

    /** What happens when the user chooses a movement of a top list (the window opens the inspector). */
    public void setOnMovementChosen(java.util.function.Consumer<RankedVm> handler) {
        this.onMovementChosen = handler;
    }

    /**
     * What happens when the user clicks a bar of the monthly chart: the month and the kind of bar (income, expense
     * or net; null for net).
     */
    public void setOnMonthChosen(java.util.function.BiConsumer<java.time.YearMonth, FlowKind> handler) {
        this.onMonthChosen = handler;
    }

    /** What happens when the user chooses a row of the volume by kind table. */
    public void setOnKindChosen(java.util.function.Consumer<FlowKind> handler) {
        this.onKindChosen = handler;
    }

    /** Connects to the presenter and shows its last answer again. */
    public void start() {
        presenter.attach(this, mapper);
    }

    /** Loads the summary of the currency (null: none chosen) and range. */
    public void load(Currency currency, DateRange range, java.util.Set<java.util.UUID> accounts) {
        presenter.load(currency, range, accounts);
    }

    @Override
    public void showLoading() {
        loading.setText(messages.get("app.loading"));
    }

    @Override
    public void showNoCurrency() {
        loading.setText("");
        notice.getChildren().clear();
        content.getChildren().setAll(new EmptyState(messages.get("summary.noCurrency")));
    }

    @Override
    public void showError(ErrorVm error) {
        loading.setText("");
        content.getChildren().clear();
        String text = codes.describe(error.code(), error.params());
        notice.getChildren().setAll(new Banner(Tone.DANGER, messages.get("summary.loadError", text)));
    }

    @Override
    public void showSummary(SummaryVm summary) {
        loading.setText("");
        notice.getChildren().clear();
        if (summary.empty()) {
            content.getChildren().setAll(new EmptyState(messages.get("summary.empty")));
            return;
        }
        Currency currency = summary.currency();
        ResponsiveGrid kpis = new ResponsiveGrid(200, GAP);
        InsightsVm insights = summary.insights();
        kpis.getChildren().addAll(
                new Card(messages.get("summary.kpi.income"),
                        withChange(amount(summary.income(), currency), insights.incomeChangePercent(), true)),
                new Card(messages.get("summary.kpi.expense"),
                        withChange(amount(summary.expense(), currency), insights.expenseChangePercent(), false)),
                new Card(messages.get("summary.kpi.net"),
                        withChange(amount(summary.net(), currency), insights.netChangePercent(), true)),
                savingsRateCard(insights.savingsRatePercent()),
                internalCard(summary.internalCount()));
        ResponsiveGrid cards = new ResponsiveGrid(440, GAP);
        cards.maxColumnsProperty().set(2);
        cards.getChildren().addAll(
                new Card(messages.get("summary.card.monthly"), monthlyChart(summary, currency)),
                new Card(messages.get("summary.card.daily"), dailyChart(summary, currency)),
                new Card(messages.get("summary.card.positions"), positionsChart(summary, currency)),
                new Card(messages.get("summary.card.kinds"), kindsTable(summary, currency)),
                new Card(messages.get("summary.card.outflows"), rankedTable(summary.outflows(), currency)),
                new Card(messages.get("summary.card.inflows"), rankedTable(summary.inflows(), currency)));
        Label note = new Label(messages.get("summary.note"));
        note.getStyleClass().add("uk-muted");
        note.setWrapText(true);
        content.getChildren().setAll(kpis, cards, note);
    }

    // -------------------------------------------------------------------------------------------- pieces

    private AmountLabel amount(BigDecimal value, Currency currency) {
        AmountLabel label = new AmountLabel(value, amount -> money(amount, currency));
        label.getStyleClass().add("arqueo-kpi-value");
        return label;
    }

    /** The amount with, under it, how much it changed in the last month against the one before (when known). */
    private Node withChange(AmountLabel amount, Double changePercent, boolean upIsGood) {
        if (changePercent == null) {
            return amount;
        }
        Tone tone;
        if (changePercent == 0) {
            tone = Tone.NEUTRAL;
        } else if ((changePercent > 0) == upIsGood) {
            tone = Tone.SUCCESS;
        } else {
            tone = Tone.DANGER;
        }
        Badge badge = new Badge(String.format(formats.formatLocale(), "%+.1f %%", changePercent), tone);
        QuickTooltip.install(badge, messages.get("summary.change.tooltip"));
        return new VBox(4, amount, badge);
    }

    private Card savingsRateCard(Double ratePercent) {
        Label value = new Label(ratePercent == null ? "-"
                : String.format(formats.formatLocale(), "%.1f %%", ratePercent));
        value.getStyleClass().add("arqueo-kpi-value");
        Tone accent = ratePercent == null ? Tone.NEUTRAL : ratePercent >= 0 ? Tone.SUCCESS : Tone.DANGER;
        Card card = new Card(messages.get("summary.kpi.savingsRate"), value, accent);
        QuickTooltip.install(card, messages.get("summary.savingsRate.tooltip"));
        return card;
    }

    private Card internalCard(int count) {
        Label value = new Label(String.valueOf(count));
        value.getStyleClass().add("arqueo-kpi-value");
        Card card = new Card(messages.get("summary.kpi.internal"), value);
        Tooltip.install(card, new Tooltip(messages.get("summary.internal.tooltip")));
        return card;
    }

    private Node monthlyChart(SummaryVm summary, Currency currency) {
        BarChartView chart = new BarChartView(messages.get("summary.axis.month"), messages.get("summary.axis.amount"),
                (series, category, value) -> messages.get("summary.tooltip.bar", series, category,
                        money(value, currency)));
        chart.setSeries(List.of(
                new BarChartViewSeries(messages.get("summary.series.income"), summary.months().stream()
                        .map(month -> new Bar(month.label(), month.income())).toList()),
                new BarChartViewSeries(messages.get("summary.series.expense"), summary.months().stream()
                        .map(month -> new Bar(month.label(), month.expense())).toList()),
                new BarChartViewSeries(messages.get("summary.series.net"), summary.months().stream()
                        .map(month -> new Bar(month.label(), month.net())).toList())));
        chart.setPrefHeight(CHART_HEIGHT);
        chart.setOnBarClicked((series, category) -> summary.months().stream()
                .filter(month -> month.label().equals(category)).findFirst().ifPresent(month -> {
                    FlowKind kind = series.equals(messages.get("summary.series.income")) ? FlowKind.INCOME
                            : series.equals(messages.get("summary.series.expense")) ? FlowKind.EXPENSE : null;
                    onMonthChosen.accept(month.month(), kind);
                }));
        return chart;
    }

    private Node dailyChart(SummaryVm summary, Currency currency) {
        LineChartView chart = lineChart(currency);
        chart.setSeries(List.of(
                new LineChartViewSeries(messages.get("summary.series.income"), summary.days().stream()
                        .map(day -> new Point(day.date(), day.income())).toList()),
                new LineChartViewSeries(messages.get("summary.series.expense"), summary.days().stream()
                        .map(day -> new Point(day.date(), day.expense())).toList())));
        return chart;
    }

    private Node positionsChart(SummaryVm summary, Currency currency) {
        LineChartView chart = lineChart(currency);
        chart.setSeries(summary.positions().stream()
                .map(position -> new LineChartViewSeries(position.accountLabel(), position.points().stream()
                        .map(point -> new Point(point.date(), point.value())).toList()))
                .toList());
        return chart;
    }

    private LineChartView lineChart(Currency currency) {
        LineChartView chart = new LineChartView(messages.get("balance.axis.date"), messages.get("summary.axis.amount"),
                formats::date, (series, date, value) -> messages.get("summary.tooltip.line", series,
                        formats.date(date), money(value, currency)));
        chart.setPrefHeight(CHART_HEIGHT);
        return chart;
    }

    private DataTable<RankedVm> rankedTable(List<RankedVm> rows, Currency currency) {
        DataTable<RankedVm> table = new DataTable<RankedVm>()
                .column(messages.get("summary.column.date"), RankedVm::dateText)
                .column(messages.get("summary.column.account"), RankedVm::accountLabel)
                .column(messages.get("summary.column.description"), RankedVm::description)
                .amountColumn(messages.get("summary.column.amount"), RankedVm::amount,
                        amount -> money(amount, currency))
                .placeholder(messages.get("summary.empty"), null);
        table.setItems(rows);
        table.setPrefHeight(CHART_HEIGHT);
        table.selectedProperty().addListener((observable, previous, chosen) -> {
            if (chosen != null) {
                onMovementChosen.accept(chosen);
            }
        });
        return table;
    }

    private DataTable<KindVm> kindsTable(SummaryVm summary, Currency currency) {
        DataTable<KindVm> table = new DataTable<KindVm>()
                .column(messages.get("summary.column.kind"), KindVm::kindLabel)
                .formattedColumn(messages.get("summary.column.movements"), KindVm::count, String::valueOf,
                        ColumnOption.RIGHT)
                .formattedColumn(messages.get("summary.column.volume"), KindVm::volume,
                        volume -> money(volume, currency), ColumnOption.RIGHT)
                .placeholder(messages.get("summary.empty"), null);
        table.setItems(summary.kinds());
        table.setPrefHeight(CHART_HEIGHT);
        table.selectedProperty().addListener((observable, previous, chosen) -> {
            if (chosen != null) {
                onKindChosen.accept(chosen.kind());
            }
        });
        return table;
    }

    private String money(double value, Currency currency) {
        return money(BigDecimal.valueOf(value), currency);
    }

    private String money(BigDecimal value, Currency currency) {
        int digits = Math.max(currency.getDefaultFractionDigits(), 0);
        return formats.money(new Money(value.setScale(digits, RoundingMode.HALF_UP), currency));
    }
}
