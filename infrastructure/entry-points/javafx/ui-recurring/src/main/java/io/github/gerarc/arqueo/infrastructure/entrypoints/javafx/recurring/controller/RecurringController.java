package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.controller;

import io.github.gerarc.arqueo.uikit.component.atom.ConclusionLabel;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.layout.VBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.Node;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.viewmodel.ChangeVm;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.component.molecule.KeyValueRows;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.controller.component.PaymentsTable;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.controller.component.ProjectionPanel;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.controller.component.RecurringKpis;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.utils.MoneyFormat;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.mapper.RecurringMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.model.PaymentVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.model.ProjectionVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.presenter.GetRecurringReportPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.utils.constants.RecurringMapperConstants;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.viewmodel.RecurringVm;
import io.github.gerarc.arqueo.uikit.component.template.ReportPage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import java.util.function.BiConsumer;
import io.github.gerarc.arqueo.uikit.component.atom.TextButton;

import java.util.Currency;

/**
 * The Recurring view: the movements that come back (same description, direction, category and currency) and
 * a projection of the balance from them over 30, 60, 90, 180 or 360 days. Its root is a scroll pane.
 */
public final class RecurringController implements View {

    private final Messages messages;
    private final Runnable showAll;
    private final BiConsumer<PaymentVm, FlowKind> onPayment;
    private final CodeMessages codes;
    private final RecurringKpis kpis;
    private final ProjectionPanel projectionPanel;
    private final PaymentsTable payments;
    private final RecurringMapper mapper;
    private final GetRecurringReportPresenter presenter;
    private final ReportPage page = new ReportPage();
    private RecurringVm shown;
    private int horizon = RecurringMapperConstants.HORIZONS.getFirst();

    public RecurringController(Messages messages, DisplayFormats formats, RecurringMapper mapper,
            GetRecurringReportPresenter presenter, Runnable showAll,
            BiConsumer<PaymentVm, FlowKind> onPayment) {
        this.onPayment = onPayment;
        this.showAll = showAll;
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        MoneyFormat money = new MoneyFormat(formats);
        this.kpis = new RecurringKpis(messages, money);
        this.projectionPanel = new ProjectionPanel(messages, formats, money);
        this.payments = new PaymentsTable(messages, money);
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

    /** Loads the report of the currency (null: none chosen) and range. */
    public void load(Currency currency, DateRange range, java.util.Set<java.util.UUID> accounts) {
        presenter.load(currency, range, accounts);
    }

    private Node changes(List<ChangeVm> changes) {
        KeyValueRows rows = new KeyValueRows();
        for (ChangeVm change : changes) {
            MutedLabel facts = new MutedLabel(change.facts());
            facts.setWrapText(true);
            rows.getChildren().add(new BorderPane(new VBox(new Label(change.description()), facts), null,
                    new Badge(change.kind(), change.tone()), null, null));
        }
        return rows;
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
        page.showError(messages.get("recurring.loadError", text));
    }

    @Override
    public void showRecurring(RecurringVm recurring) {
        page.ready();
        shown = recurring;
        render();
    }

    private void render() {
        RecurringVm recurring = shown;
        if (recurring.empty()) {
            page.content().getChildren().setAll(new EmptyState(messages.get("recurring.empty")),
                    new TextButton(messages.get("empty.showAll"), showAll));
            return;
        }
        Currency currency = recurring.currency();
        ProjectionVm projection = recurring.projections().stream()
                .filter(each -> each.horizonDays() == horizon).findFirst().orElse(recurring.projections().getFirst());
        Label note = new MutedLabel(messages.get("recurring.note"));
        note.setWrapText(true);
        String conclusion = projection.negativeDays() == 0
                ? messages.get("recurring.conclusion.holds", String.valueOf(projection.horizonDays()))
                : messages.get("recurring.conclusion.negative", String.valueOf(projection.negativeDays()),
                        String.valueOf(projection.horizonDays()));
        List<Node> nodes = new ArrayList<>(List.of(new ConclusionLabel(conclusion), kpis.build(recurring, projection),
                new Card(messages.get("recurring.card.projection"), projectionPanel.build(projection, currency,
                        days -> {
                            horizon = days;
                            render();
                        })),
                new Card(messages.get("recurring.card.payments"), payments.build(recurring.payments(), currency,
                        payment -> onPayment.accept(payment,
                                payment.average().signum() < 0 ? FlowKind.EXPENSE : FlowKind.INCOME))),
                note));
        if (!recurring.changes().isEmpty()) {
            // Above the table of payments.
            nodes.add(nodes.size() - 2, new Card(messages.get("recurring.card.changes"), changes(recurring.changes())));
        }
        page.content().getChildren().setAll(nodes);
    }
}
