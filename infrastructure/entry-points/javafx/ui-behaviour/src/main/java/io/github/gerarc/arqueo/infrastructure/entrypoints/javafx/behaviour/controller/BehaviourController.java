package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.controller;

import java.time.DayOfWeek;
import java.time.format.TextStyle;
import java.util.function.Consumer;
import java.time.LocalDate;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.model.WeekdayVm;
import java.util.Comparator;
import io.github.gerarc.arqueo.uikit.component.atom.ConclusionLabel;
import java.util.Optional;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.controller.component.SmallSpendingPanel;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.controller.component.BehaviourCharts;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.mapper.BehaviourMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.model.YearVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.presenter.GetBehaviourReportPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.viewmodel.BehaviourVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.uikit.component.template.ReportPage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.MoneyParts;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.molecule.Figure;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.molecule.ResponsiveGrid;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.utils.constants.BehaviourControllerConstants.GAP;

/**
 * The Behaviour view: when the money is spent. Spending by day of the week, the two halves of the month and one
 * calendar heat map per year. Its root is a scroll pane; the logic lives in the presenter.
 */
public final class BehaviourController implements View {

    private final Messages messages;
    private final DisplayFormats formats;
    private final Consumer<LocalDate> openDay;
    private final Runnable openSpending;
    private final CodeMessages codes;
    private final MoneyFormat money;
    private final BehaviourCharts charts;
    private final BehaviourMapper mapper;
    private final GetBehaviourReportPresenter presenter;
    private final ReportPage page = new ReportPage();
    private final SmallSpendingPanel small;

    public BehaviourController(Messages messages, DisplayFormats formats, BehaviourMapper mapper,
            GetBehaviourReportPresenter presenter, SmallSpendingPanel small,
            Consumer<LocalDate> openDay, Runnable openSpending) {
        this.openDay = openDay;
        this.openSpending = openSpending;
        this.small = small;
        this.messages = messages;
        this.formats = formats;
        this.codes = new CodeMessages(messages);
        this.money = new MoneyFormat(formats);
        this.charts = new BehaviourCharts(messages, formats, money);
        this.mapper = mapper;
        this.presenter = presenter;
        page.showPlaceholder(new EmptyState(messages.get("summary.noCurrency")));
    }

    public ScrollPane root() {
        return page.root();
    }

    /** Connects to the presenter and shows its last answer again. */
    public void start() {
        presenter.attach(this, mapper);
    }

    /** Loads the behaviour of the currency (null: none chosen) and range. */
    public void load(Currency currency, DateRange range, Set<UUID> accounts) {
        small.show(currency == null || range == null ? Optional.empty()
                : Optional.of(new SummaryQuery(currency, range, accounts)));
        presenter.load(currency, range, accounts);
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
        page.showError(messages.get("behaviour.loadError", text));
    }

    @Override
    public void showBehaviour(BehaviourVm behaviour) {
        page.ready();
        if (behaviour.empty()) {
            page.content().getChildren().setAll(new EmptyState(messages.get("behaviour.empty")));
            return;
        }
        Currency currency = behaviour.currency();
        ResponsiveGrid kpis = new ResponsiveGrid(260, GAP);
        kpis.getChildren().addAll(
                tile("behaviour.kpi.total", behaviour.totalSpent(), currency)
                        .opens(openSpending, messages.get("behaviour.kpi.openMovements")),
                tile("behaviour.kpi.first", behaviour.firstFortnight(), currency),
                tile("behaviour.kpi.second", behaviour.secondFortnight(), currency));
        ResponsiveGrid grid = new ResponsiveGrid(440, GAP);
        grid.maxColumnsProperty().set(2);
        grid.getChildren().addAll(
                new Card(messages.get("behaviour.card.weekday"), charts.weekday(behaviour, currency)),
                new Card(messages.get("behaviour.card.fortnight"), charts.fortnights(behaviour, currency)));
        List<Node> nodes = new ArrayList<>(List.of(kpis, grid));
        for (YearVm year : behaviour.years()) {
            nodes.add(new Card(messages.get("behaviour.card.calendar", year.year()), charts.calendar(year, openDay)));
        }
        ResponsiveGrid shape = new ResponsiveGrid(260, GAP);
        shape.getChildren().addAll(tile("behaviour.kpi.fixed", behaviour.fixed(), currency),
                tile("behaviour.kpi.variable", behaviour.variable(), currency));
        nodes.add(1, shape);
        nodes.add(new Card(messages.get("behaviour.card.small"), small.node()));
        Label note = new MutedLabel(messages.get("behaviour.note"));
        note.setWrapText(true);
        nodes.add(note);
        page.content().getChildren().setAll(nodes);
        behaviour.weekdays().stream().filter(day -> day.spent() > 0).max(Comparator.comparingDouble(WeekdayVm::spent))
                .ifPresent(day -> page.content().getChildren().add(0,
                        new ConclusionLabel(messages.get("behaviour.conclusion",
                                // The weekdays come Monday first; the sentence takes the whole name, not the axis one.
                                DayOfWeek.of(behaviour.weekdays().indexOf(day) + 1)
                                        .getDisplayName(TextStyle.FULL, formats.formatLocale())))));
    }

    private Card tile(String labelKey, double value, Currency currency) {
        MoneyParts parts = money.headline(BigDecimal.valueOf(value), currency);
        return new Card(null, new Figure(messages.get(labelKey), parts.whole(), parts.fraction()).compact());
    }
}
