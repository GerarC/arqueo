package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.controller;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.utils.constants.RecurringControllerConstants.CHART_HEIGHT;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.utils.constants.RecurringControllerConstants.GAP;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.utils.constants.RecurringControllerConstants.TABLE_HEIGHT;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.mapper.RecurringMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.model.PaymentVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.model.ProjectionVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.presenter.GetRecurringReportPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.utils.constants.RecurringMapperConstants;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.viewmodel.RecurringVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.atom.AmountLabel;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.molecule.ResponsiveGrid;
import io.github.gerarc.arqueo.uikit.component.molecule.SegmentedToggle;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.component.organism.LineChartView;
import io.github.gerarc.arqueo.uikit.component.organism.model.LineChartViewSeries;
import io.github.gerarc.arqueo.uikit.component.organism.model.Point;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

/**
 * The Recurring view: the movements that come back (same description, direction and currency at least twice) and
 * a projection of the balance from them over 30, 60 or 90 days. Its root is a scroll pane.
 */
public final class RecurringController implements View {

    private final Messages messages;
    private final CodeMessages codes;
    private final DisplayFormats formats;
    private final RecurringMapper mapper;
    private final GetRecurringReportPresenter presenter;
    private final VBox notice = new VBox(6);
    private final Label loading = new Label();
    private final VBox content = new VBox(GAP);
    private final ScrollPane root;
    private RecurringVm shown;
    private int horizon = RecurringMapperConstants.HORIZONS.getFirst();

    public RecurringController(Messages messages, DisplayFormats formats, RecurringMapper mapper,
            GetRecurringReportPresenter presenter) {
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

    /** Loads the report of the currency (null: none chosen) and range. */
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
        notice.getChildren().setAll(new Banner(Tone.DANGER, messages.get("recurring.loadError", text)));
    }

    @Override
    public void showRecurring(RecurringVm recurring) {
        loading.setText("");
        notice.getChildren().clear();
        shown = recurring;
        render();
    }

    private void render() {
        RecurringVm recurring = shown;
        if (recurring.empty()) {
            content.getChildren().setAll(new EmptyState(messages.get("recurring.empty")));
            return;
        }
        Currency currency = recurring.currency();
        ProjectionVm projection = recurring.projections().stream()
                .filter(each -> each.horizonDays() == horizon).findFirst().orElse(recurring.projections().getFirst());
        ResponsiveGrid kpis = new ResponsiveGrid(200, GAP);
        kpis.getChildren().addAll(
                new Card(messages.get("recurring.kpi.count"), plain(String.valueOf(recurring.payments().size()))),
                new Card(messages.get("recurring.kpi.starting"), amount(recurring.startingBalance(), currency)),
                new Card(messages.get("recurring.kpi.minimum"), amount(projection.minimum(), currency)),
                new Card(messages.get("recurring.kpi.negativeDays"), plain(String.valueOf(projection.negativeDays())),
                        projection.negativeDays() == 0 ? Tone.SUCCESS : Tone.DANGER));
        SegmentedToggle<Integer> horizons = new SegmentedToggle<>(RecurringMapperConstants.HORIZONS,
                days -> messages.get("recurring.horizon", days));
        horizons.setSelected(projection.horizonDays());
        horizons.selectedProperty().addListener((observable, previous, chosen) -> {
            if (chosen != null && chosen != horizon) {
                horizon = chosen;
                render();
            }
        });
        VBox projectionBox = new VBox(8, horizons, projectionChart(projection, currency));
        Label note = new Label(messages.get("recurring.note"));
        note.getStyleClass().add("uk-muted");
        note.setWrapText(true);
        content.getChildren().setAll(kpis,
                new Card(messages.get("recurring.card.projection"), projectionBox),
                new Card(messages.get("recurring.card.payments"), paymentsTable(recurring, currency)),
                note);
    }

    // -------------------------------------------------------------------------------------------- pieces

    private Node plain(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("arqueo-kpi-value");
        return label;
    }

    private AmountLabel amount(BigDecimal value, Currency currency) {
        AmountLabel label = new AmountLabel(value, number -> money(number, currency));
        label.getStyleClass().add("arqueo-kpi-value");
        return label;
    }

    private Node projectionChart(ProjectionVm projection, Currency currency) {
        LineChartView chart = new LineChartView(messages.get("balance.axis.date"),
                messages.get("recurring.axis.balance"), formats::date,
                (series, date, value) -> messages.get("summary.tooltip.line", series, formats.date(date),
                        money(BigDecimal.valueOf(value), currency)));
        chart.setSeries(List.of(new LineChartViewSeries(messages.get("recurring.series.projected"),
                projection.points().stream()
                        .map(point -> new Point(point.date(), point.value())).toList())));
        chart.setPrefHeight(CHART_HEIGHT);
        return chart;
    }

    private DataTable<PaymentVm> paymentsTable(RecurringVm recurring, Currency currency) {
        DataTable<PaymentVm> table = new DataTable<PaymentVm>()
                .column(messages.get("recurring.column.description"), PaymentVm::description)
                .formattedColumn(messages.get("recurring.column.times"), PaymentVm::occurrences, String::valueOf,
                        ColumnOption.RIGHT)
                .column(messages.get("recurring.column.first"), PaymentVm::firstText)
                .column(messages.get("recurring.column.last"), PaymentVm::lastText)
                .amountColumn(messages.get("recurring.column.average"), PaymentVm::average,
                        number -> money(number, currency))
                .column(messages.get("recurring.column.cadence"), PaymentVm::cadenceText)
                .placeholder(messages.get("recurring.empty"), null);
        table.setItems(recurring.payments());
        table.setPrefHeight(TABLE_HEIGHT);
        return table;
    }

    private String money(BigDecimal value, Currency currency) {
        int digits = Math.max(currency.getDefaultFractionDigits(), 0);
        return formats.money(new Money(value.setScale(digits, RoundingMode.HALF_UP), currency));
    }
}
