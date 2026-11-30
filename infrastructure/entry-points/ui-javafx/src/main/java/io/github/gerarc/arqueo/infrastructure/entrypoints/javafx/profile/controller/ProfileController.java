package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.controller;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.utils.constants.ProfileControllerConstants.CHART_HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.utils.constants.ProfileControllerConstants.GAP;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.utils.constants.ProfileControllerConstants.TOP_CATEGORIES;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.mapper.ProfileMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.model.CategoryVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.presenter.GetFinancialProfilePresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.viewmodel.ProfileVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.atom.AmountLabel;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.molecule.ResponsiveGrid;
import io.github.gerarc.arqueo.uikit.component.organism.BarChartView;
import io.github.gerarc.arqueo.uikit.component.organism.LineChartView;
import io.github.gerarc.arqueo.uikit.component.organism.model.Bar;
import io.github.gerarc.arqueo.uikit.component.organism.model.BarChartViewSeries;
import io.github.gerarc.arqueo.uikit.component.organism.model.LineChartViewSeries;
import io.github.gerarc.arqueo.uikit.component.organism.model.Point;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

/**
 * The Profile view: how the person is doing. Income, spending, savings rate, financial costs, net worth over time,
 * liquidity and debt. Its root is a scroll pane; the logic lives in the presenter.
 */
public final class ProfileController implements View {

    private final Messages messages;
    private final CodeMessages codes;
    private final DisplayFormats formats;
    private final ProfileMapper mapper;
    private final GetFinancialProfilePresenter presenter;
    private final VBox notice = new VBox(6);
    private final Label loading = new Label();
    private final VBox content = new VBox(GAP);
    private final ScrollPane root;

    public ProfileController(Messages messages, DisplayFormats formats, ProfileMapper mapper,
            GetFinancialProfilePresenter presenter) {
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

    /** Loads the profile of the currency (null: none chosen), range and accounts. */
    public void load(Currency currency, DateRange range, Set<UUID> accounts) {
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
        notice.getChildren().setAll(new Banner(Tone.DANGER, messages.get("profile.loadError", text)));
    }

    @Override
    public void showProfile(ProfileVm profile) {
        loading.setText("");
        notice.getChildren().clear();
        if (profile.empty()) {
            content.getChildren().setAll(new EmptyState(messages.get("profile.empty")));
            return;
        }
        Currency currency = profile.currency();
        List<Node> nodes = new ArrayList<>();

        ResponsiveGrid flow = new ResponsiveGrid(200, GAP);
        flow.getChildren().addAll(
                card("summary.kpi.income", amount(profile.income(), currency)),
                card("summary.kpi.expense", amount(profile.spent(), currency)),
                card("summary.kpi.net", amount(profile.net(), currency)),
                card("summary.kpi.savingsRate", text(percent(profile.savingsRate()))),
                card("profile.kpi.averageSpend", amount(profile.averageSpend(), currency)));
        nodes.add(flow);

        ResponsiveGrid position = new ResponsiveGrid(200, GAP);
        position.getChildren().addAll(
                card("profile.kpi.netWorth", amountOrDash(profile.netWorth(), currency)),
                card("profile.kpi.liquid", amountOrDash(profile.liquid(), currency)),
                card("profile.kpi.runway", text(profile.runwayMonths() == null ? "-"
                        : messages.get("profile.months", format(profile.runwayMonths(), 1)))),
                card("profile.kpi.debts", amountOrDash(profile.debts(), currency)),
                card("profile.kpi.debtRatio", text(percent(profile.debtRatio()))));
        nodes.add(position);

        ResponsiveGrid charts = new ResponsiveGrid(440, GAP);
        charts.maxColumnsProperty().set(2);
        if (!profile.categories().isEmpty()) {
            charts.getChildren().add(new Card(messages.get("profile.card.categories"), categoryChart(profile)));
        }
        if (!profile.worth().isEmpty()) {
            charts.getChildren().add(new Card(messages.get("profile.card.netWorth"), worthChart(profile)));
        }
        if (!charts.getChildren().isEmpty()) {
            nodes.add(charts);
        }

        ResponsiveGrid costs = new ResponsiveGrid(200, GAP);
        costs.getChildren().add(card("profile.kpi.costs", amount(profile.totalCosts(), currency)));
        costs.getChildren().add(card("profile.kpi.costsShare", text(percent(profile.costsShare()))));
        profile.costs().forEach(line -> costs.getChildren().add(new Card(line.label(), amount(line.amount(), currency))));
        nodes.add(new Card(messages.get("profile.card.costs"), costs));

        Label note = new Label(messages.get("profile.note"));
        note.getStyleClass().add("uk-muted");
        note.setWrapText(true);
        nodes.add(note);
        content.getChildren().setAll(nodes);
    }

    // -------------------------------------------------------------------------------------------- pieces

    private Card card(String titleKey, Node value) {
        return new Card(messages.get(titleKey), value);
    }

    private Node amount(double value, Currency currency) {
        AmountLabel label = new AmountLabel(BigDecimal.valueOf(value), amount -> money(amount, currency));
        label.getStyleClass().add("arqueo-kpi-value");
        return label;
    }

    private Node amountOrDash(Double value, Currency currency) {
        return value == null ? text("-") : amount(value, currency);
    }

    private Node text(String value) {
        Label label = new Label(value);
        label.getStyleClass().add("arqueo-kpi-value");
        return label;
    }

    private Node categoryChart(ProfileVm profile) {
        Currency currency = profile.currency();
        BarChartView chart = new BarChartView(messages.get("profile.axis.category"),
                messages.get("summary.axis.amount"),
                (series, category, value) -> messages.get("summary.tooltip.bar", series, category,
                        money(BigDecimal.valueOf(value), currency)));
        List<CategoryVm> top = profile.categories().stream().limit(TOP_CATEGORIES).toList();
        chart.setSeries(List.of(new BarChartViewSeries(messages.get("profile.series.spent"),
                top.stream().map(c -> new Bar(c.label(), c.amount())).toList())));
        chart.setPrefHeight(CHART_HEIGHT);
        return chart;
    }

    private Node worthChart(ProfileVm profile) {
        Currency currency = profile.currency();
        LineChartView chart = new LineChartView(messages.get("balance.axis.date"), messages.get("summary.axis.amount"),
                formats::date, (series, date, value) -> messages.get("summary.tooltip.line", series,
                        formats.date(date), money(BigDecimal.valueOf(value), currency)));
        chart.setSeries(List.of(
                new LineChartViewSeries(messages.get("profile.series.netWorth"), profile.worth().stream()
                        .map(w -> new Point(w.date(), w.netWorth())).toList()),
                new LineChartViewSeries(messages.get("profile.series.assets"), profile.worth().stream()
                        .map(w -> new Point(w.date(), w.assets())).toList()),
                new LineChartViewSeries(messages.get("profile.series.debts"), profile.worth().stream()
                        .map(w -> new Point(w.date(), w.debts())).toList())));
        chart.setPrefHeight(CHART_HEIGHT);
        return chart;
    }

    private String percent(Double fraction) {
        return fraction == null ? "-" : format(fraction * 100, 1) + " %";
    }

    private String format(double value, int decimals) {
        return String.format(formats.formatLocale(), "%." + decimals + "f", value);
    }

    private String money(BigDecimal value, Currency currency) {
        int digits = Math.max(currency.getDefaultFractionDigits(), 0);
        return formats.money(new Money(value.setScale(digits, RoundingMode.HALF_UP), currency));
    }
}
