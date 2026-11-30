package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.controller;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.utils.constants.BehaviourControllerConstants.CHART_HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.utils.constants.BehaviourControllerConstants.GAP;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.mapper.BehaviourMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.model.HeatCellVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.model.YearVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.presenter.GetBehaviourReportPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.viewmodel.BehaviourVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.atom.AmountLabel;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.molecule.ResponsiveGrid;
import io.github.gerarc.arqueo.uikit.component.organism.BarChartView;
import io.github.gerarc.arqueo.uikit.component.organism.CalendarHeatMap;
import io.github.gerarc.arqueo.uikit.component.organism.model.Bar;
import io.github.gerarc.arqueo.uikit.component.organism.model.BarChartViewSeries;
import io.github.gerarc.arqueo.uikit.component.organism.model.Cell;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

/**
 * The Behaviour view: when the money is spent. Spending by day of the week, the two halves of the month and one
 * calendar heat map per year. Its root is a scroll pane; the logic lives in the presenter.
 */
public final class BehaviourController implements View {

    private final Messages messages;
    private final CodeMessages codes;
    private final DisplayFormats formats;
    private final BehaviourMapper mapper;
    private final GetBehaviourReportPresenter presenter;
    private final VBox notice = new VBox(6);
    private final Label loading = new Label();
    private final VBox content = new VBox(GAP);
    private final ScrollPane root;

    public BehaviourController(Messages messages, DisplayFormats formats, BehaviourMapper mapper,
            GetBehaviourReportPresenter presenter) {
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

    /** Connects to the presenter and shows its last answer again. */
    public void start() {
        presenter.attach(this, mapper);
    }

    /** Loads the behaviour of the currency (null: none chosen) and range. */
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
        notice.getChildren().setAll(new Banner(Tone.DANGER, messages.get("behaviour.loadError", text)));
    }

    @Override
    public void showBehaviour(BehaviourVm behaviour) {
        loading.setText("");
        notice.getChildren().clear();
        if (behaviour.empty()) {
            content.getChildren().setAll(new EmptyState(messages.get("behaviour.empty")));
            return;
        }
        Currency currency = behaviour.currency();
        ResponsiveGrid kpis = new ResponsiveGrid(200, GAP);
        kpis.getChildren().addAll(
                new Card(messages.get("behaviour.kpi.total"), amount(behaviour.totalSpent(), currency)),
                new Card(messages.get("behaviour.kpi.first"), amount(behaviour.firstFortnight(), currency)),
                new Card(messages.get("behaviour.kpi.second"), amount(behaviour.secondFortnight(), currency)));
        ResponsiveGrid charts = new ResponsiveGrid(440, GAP);
        charts.maxColumnsProperty().set(2);
        charts.getChildren().addAll(
                new Card(messages.get("behaviour.card.weekday"), weekdayChart(behaviour, currency)),
                new Card(messages.get("behaviour.card.fortnight"), fortnightChart(behaviour, currency)));
        List<Node> nodes = new ArrayList<>(List.of(kpis, charts));
        for (YearVm year : behaviour.years()) {
            nodes.add(new Card(messages.get("behaviour.card.calendar", year.year()), calendar(year)));
        }
        Label note = new Label(messages.get("behaviour.note"));
        note.getStyleClass().add("uk-muted");
        note.setWrapText(true);
        nodes.add(note);
        content.getChildren().setAll(nodes);
    }

    // -------------------------------------------------------------------------------------------- pieces

    private AmountLabel amount(double value, Currency currency) {
        AmountLabel label = new AmountLabel(BigDecimal.valueOf(value), amount -> money(amount, currency));
        label.getStyleClass().add("arqueo-kpi-value");
        return label;
    }

    private Node weekdayChart(BehaviourVm behaviour, Currency currency) {
        BarChartView chart = new BarChartView(messages.get("behaviour.axis.weekday"),
                messages.get("summary.axis.amount"),
                (series, category, value) -> messages.get("summary.tooltip.bar", series, category,
                        money(BigDecimal.valueOf(value), currency)));
        chart.setSeries(List.of(new BarChartViewSeries(messages.get("behaviour.series.spent"),
                behaviour.weekdays().stream().map(day -> new Bar(day.label(), day.spent())).toList())));
        chart.setPrefHeight(CHART_HEIGHT);
        return chart;
    }

    private Node fortnightChart(BehaviourVm behaviour, Currency currency) {
        String first = messages.get("behaviour.fortnight.first") + ": "
                + money(BigDecimal.valueOf(behaviour.firstFortnight()), currency);
        String second = messages.get("behaviour.fortnight.second") + ": "
                + money(BigDecimal.valueOf(behaviour.secondFortnight()), currency);
        PieChart chart = new PieChart(javafx.collections.FXCollections.observableArrayList(
                new PieChart.Data(first, behaviour.firstFortnight()),
                new PieChart.Data(second, behaviour.secondFortnight())));
        chart.setLegendVisible(true);
        chart.setLabelsVisible(false);
        chart.setAnimated(false);
        double total = behaviour.firstFortnight() + behaviour.secondFortnight();
        for (PieChart.Data slice : chart.getData()) {
            String share = total <= 0 ? "0" : String.valueOf(Math.round(slice.getPieValue() * 100 / total));
            String text = slice.getName() + " (" + share + " %)";
            // A slice gets its node when the chart is laid out, not when the data is added.
            if (slice.getNode() != null) {
                QuickTooltip.install(slice.getNode(), text);
            }
            slice.nodeProperty().addListener((observable, previous, node) -> {
                if (node != null) {
                    QuickTooltip.install(node, text);
                }
            });
        }
        chart.setPrefHeight(CHART_HEIGHT);
        return chart;
    }

    private Node calendar(YearVm year) {
        Map<LocalDate, Cell> cells = new HashMap<>();
        for (HeatCellVm cell : year.cells()) {
            cells.put(cell.date(), new Cell(cell.level(), cell.tooltip()));
        }
        CalendarHeatMap map = new CalendarHeatMap(year.year(), cells,
                month -> month.getDisplayName(TextStyle.SHORT, formats.formatLocale()),
                this::weekdayInitial,
                date -> messages.get("behaviour.tooltip.noSpending", formats.dateWithWeekday(date)));
        ScrollPane scroll = new ScrollPane(map);
        scroll.setFitToHeight(true);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("arqueo-summary");
        return scroll;
    }

    /** The one-letter name of a day of the week, as people write it in the language of the window. */
    private String weekdayInitial(java.time.DayOfWeek day) {
        return switch (day) {
            case MONDAY -> messages.get("behaviour.weekday.monday");
            case TUESDAY -> messages.get("behaviour.weekday.tuesday");
            case WEDNESDAY -> messages.get("behaviour.weekday.wednesday");
            case THURSDAY -> messages.get("behaviour.weekday.thursday");
            case FRIDAY -> messages.get("behaviour.weekday.friday");
            case SATURDAY -> messages.get("behaviour.weekday.saturday");
            case SUNDAY -> messages.get("behaviour.weekday.sunday");
        };
    }

    private String money(BigDecimal value, Currency currency) {
        int digits = Math.max(currency.getDefaultFractionDigits(), 0);
        return formats.money(new Money(value.setScale(digits, RoundingMode.HALF_UP), currency));
    }
}
