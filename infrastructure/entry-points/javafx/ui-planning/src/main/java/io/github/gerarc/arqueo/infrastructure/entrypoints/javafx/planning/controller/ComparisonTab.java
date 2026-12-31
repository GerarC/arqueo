package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.controller;

import java.util.function.Consumer;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.uikit.component.atom.ConclusionLabel;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import io.github.gerarc.arqueo.uikit.component.atom.TextButton;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel.SpendingDriverVm;
import java.util.Optional;
import java.util.function.BiConsumer;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.planning.model.ComparisonMode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.mapper.ComparisonMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.model.ComparisonView;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.model.PlanningTab;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.presenter.GetPeriodComparisonPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel.CategoryChangeVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel.ComparisonVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel.FigureChangeVm;
import io.github.gerarc.arqueo.uikit.component.template.ReportPage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.MoneyParts;
import io.github.gerarc.arqueo.uikit.component.atom.DeltaChip;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.molecule.Figure;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.molecule.ResponsiveGrid;
import io.github.gerarc.arqueo.uikit.component.molecule.SegmentedToggle;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.ChangeText;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.utils.constants.PlanningControllerConstants.GAP;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.utils.constants.PlanningControllerConstants.TILE_MIN_WIDTH;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.utils.constants.PlanningControllerConstants.TOOLBAR_PADDING;

/**
 * The comparison tab: income, spending, net and costs of the chosen range against an earlier one, and the spending
 * per category with its change. Green and red only mark the sign of a change.
 */
public final class ComparisonTab implements PlanningTab, ComparisonView {

    private final Messages messages;
    private final DisplayFormats formats;
    private final CodeMessages codes;
    private final MoneyFormat money;
    private final ChangeText changeText;
    private final ComparisonMapper mapper;
    private final GetPeriodComparisonPresenter presenter;
    private final BiConsumer<Optional<UUID>, DateRange> openCategory;
    private final Consumer<FlowKind> openKind;
    private final VBox drivers = new VBox();
    private final ReportPage page = new ReportPage();
    private final VBox root;

    public ComparisonTab(Messages messages, DisplayFormats formats, ComparisonMapper mapper,
            GetPeriodComparisonPresenter presenter, BiConsumer<Optional<UUID>, DateRange> openCategory,
            Consumer<FlowKind> openKind) {
        this.openCategory = openCategory;
        this.openKind = openKind;
        this.messages = messages;
        this.formats = formats;
        this.codes = new CodeMessages(messages);
        this.money = new MoneyFormat(formats);
        this.changeText = new ChangeText(messages, formats);
        this.mapper = mapper;
        this.presenter = presenter;
        SegmentedToggle<ComparisonMode> toggle = new SegmentedToggle<>(List.of(ComparisonMode.values()),
                mode -> messages.get(mode == ComparisonMode.PREVIOUS_PERIOD ? "planning.mode.previous"
                        : "planning.mode.lastYear"));
        toggle.selectedProperty().addListener((observable, previous, mode) -> {
            if (mode != null) {
                presenter.changeMode(mode);
            }
        });
        VBox bar = new VBox(toggle);
        bar.setPadding(new Insets(TOOLBAR_PADDING, TOOLBAR_PADDING, 0, TOOLBAR_PADDING));
        root = new VBox(bar, page.root());
        VBox.setVgrow(page.root(), javafx.scene.layout.Priority.ALWAYS);
        page.showPlaceholder(new EmptyState(messages.get("summary.noCurrency")));
    }

    @Override
    public String title() {
        return messages.get("planning.tab.comparison");
    }

    @Override
    public Node root() {
        return root;
    }

    @Override
    public void start() {
        presenter.attach(this, mapper);
    }

    @Override
    public void load(Currency currency, DateRange range, Set<UUID> accounts) {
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
        page.showError(messages.get("planning.loadError", codes.describe(error.code(), error.params())));
    }

    @Override
    public void showComparison(ComparisonVm comparison) {
        page.ready();
        if (comparison.empty()) {
            page.content().getChildren().setAll(new EmptyState(messages.get("planning.comparison.empty")));
            return;
        }
        List<Node> nodes = new ArrayList<>();
        Label heading = new Label(messages.get("planning.comparison.range", comparison.currentRange(),
                comparison.previousRange()));
        heading.getStyleClass().add("uk-muted");
        heading.setWrapText(true);
        nodes.add(heading);
        comparison.figures().stream().filter(figure -> "summary.kpi.expense".equals(figure.labelKey())).findFirst()
                .ifPresent(spending -> nodes.add(new ConclusionLabel(messages.get(
                        spending.difference() > 0 ? "planning.conclusion.more" : "planning.conclusion.less",
                        money.format(BigDecimal.valueOf(Math.abs(spending.difference())), comparison.currency())))));
        nodes.add(figures(comparison));
        if (!comparison.categories().isEmpty()) {
            nodes.add(new Card(messages.get("planning.card.categories"), categories(comparison)));
            drivers.getChildren().clear();
            nodes.add(drivers);
        }
        page.content().getChildren().setAll(nodes);
    }

    private ResponsiveGrid figures(ComparisonVm comparison) {
        ResponsiveGrid grid = new ResponsiveGrid(TILE_MIN_WIDTH, GAP);
        Currency currency = comparison.currency();
        for (FigureChangeVm figure : comparison.figures()) {
            grid.getChildren().add(tile(figure, currency));
        }
        grid.getChildren().add(savingsRateTile(comparison));
        return grid;
    }

    private Card tile(FigureChangeVm change, Currency currency) {
        MoneyParts parts = money.headline(BigDecimal.valueOf(change.current()), currency);
        Figure figure = new Figure(messages.get(change.labelKey()), parts.whole(), parts.fraction()).compact();
        figure.setTrailing(chip(change.current(), change.previous(), change.upIsGood(), currency));
        Label previous = new MutedLabel(messages.get("planning.previous", money.format(change.previous(), currency)));
        Card card = new Card(null, new VBox(4, figure, previous));
        FlowKind kind = "summary.kpi.income".equals(change.labelKey()) ? FlowKind.INCOME
                : "summary.kpi.expense".equals(change.labelKey()) ? FlowKind.EXPENSE : null;
        // Only the figures that are a sum of movements have a list behind them.
        return kind == null ? card
                : card.opens(() -> openKind.accept(kind), messages.get("planning.openMovements"));
    }

    private Card savingsRateTile(ComparisonVm comparison) {
        Figure figure = new Figure(messages.get("summary.kpi.savingsRate"), percent(comparison.currentSavingsRate()))
                .compact();
        if (comparison.currentSavingsRate() != null && comparison.previousSavingsRate() != null) {
            double points = (comparison.currentSavingsRate() - comparison.previousSavingsRate()) * 100;
            figure.setTrailing(new DeltaChip(String.format(formats.formatLocale(), "%+.1f %s", points,
                    messages.get("planning.points")), tone(points, true)));
        }
        Label previous = new MutedLabel(messages.get("planning.previous", percent(comparison.previousSavingsRate())));
        return new Card(null, new VBox(4, figure, previous));
    }

    private DataTable<CategoryChangeVm> categories(ComparisonVm comparison) {
        Currency currency = comparison.currency();
        DataTable<CategoryChangeVm> table = new DataTable<>();
        table.column(messages.get("planning.column.category"), CategoryChangeVm::label)
                .column(messages.get("planning.column.current"), row -> money.format(row.current(), currency),
                        ColumnOption.RIGHT)
                .column(messages.get("planning.column.previous"), row -> money.format(row.previous(), currency),
                        ColumnOption.RIGHT)
                .nodeColumn(messages.get("planning.column.change"),
                        row -> chip(row.current(), row.previous(), false, currency), null,
                        row -> chip(row.current(), row.previous(), false, currency).getText(),
                        ColumnOption.RIGHT);
        table.setItems(comparison.categories());
        table.selectedProperty().addListener((observable, previous, row) -> explain(comparison, row));
        table.setPrefHeight(Math.min(420, 56 + 36.0 * comparison.categories().size()));
        return table;
    }

    /** A change as a percentage chip; without an earlier figure there is no percentage to show. */
    /** Fills the panel under the categories with what was bought in each period under the chosen one. */
    private void explain(ComparisonVm comparison, CategoryChangeVm row) {
        if (row == null) {
            drivers.getChildren().clear();
            return;
        }
        Currency currency = comparison.currency();
        DataTable<SpendingDriverVm> table = new DataTable<>();
        table.column(messages.get("planning.column.description"), SpendingDriverVm::description)
                .column(messages.get("planning.column.current"),
                        line -> times(line.current(), line.currentCount(), currency), ColumnOption.RIGHT)
                .column(messages.get("planning.column.previous"),
                        line -> times(line.previous(), line.previousCount(), currency), ColumnOption.RIGHT)
                .column(messages.get("planning.column.change"),
                        line -> (line.difference() > 0 ? "+" : "") + money.format(line.difference(), currency),
                        ColumnOption.RIGHT);
        table.setItems(row.drivers());
        table.setPrefHeight(Math.min(420, 56 + 36.0 * row.drivers().size()));
        Card card = new Card(messages.get("planning.card.drivers", row.label()), table);
        card.action(new TextButton(messages.get("planning.drivers.open"),
                () -> openCategory.accept(row.categoryId(), comparison.current())));
        drivers.getChildren().setAll(card);
    }

    private String times(double amount, int count, Currency currency) {
        return count == 0 ? "-" : money.format(amount, currency) + " (" + count + ")";
    }

    private DeltaChip chip(double current, double previous, boolean upIsGood, Currency currency) {
        if (previous == 0) {
            return new DeltaChip(messages.get("planning.delta.noBase"), Tone.NEUTRAL);
        }
        String text = changeText.describe(BigDecimal.valueOf(current), BigDecimal.valueOf(previous), currency)
                .orElse("=");
        return new DeltaChip(text, tone(current - previous, upIsGood));
    }

    private static Tone tone(double change, boolean upIsGood) {
        if (change == 0) {
            return Tone.NEUTRAL;
        }
        return (change > 0) == upIsGood ? Tone.SUCCESS : Tone.DANGER;
    }

    private String percent(Double fraction) {
        return fraction == null ? "-" : String.format(formats.formatLocale(), "%.1f %%", fraction * 100);
    }
}
