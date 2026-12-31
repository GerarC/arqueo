package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.controller.component;

import io.github.gerarc.arqueo.domain.analytics.api.GetSmallSpendingServicePort;
import io.github.gerarc.arqueo.domain.analytics.model.SmallSpendGroup;
import io.github.gerarc.arqueo.domain.analytics.model.SmallSpending;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.uikit.component.atom.AmountField;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.behaviour.utils.constants.SmallSpendingPanelConstants.GROUPS_SHOWN;

/**
 * Small purchases: the user says how much counts as small and sees how much they add up to. The panel outlives the
 * reloads of the view, so the limit stays.
 */
public final class SmallSpendingPanel {

    private final UiContext ui;
    private final GetSmallSpendingServicePort service;
    private final AmountField limit = new AmountField(null);
    private final Label summary = new Label();
    private final VBox rows = new VBox(6);
    private final VBox root;
    private Optional<SummaryQuery> query = Optional.empty();
    private long request;

    public SmallSpendingPanel(UiContext ui, GetSmallSpendingServicePort service) {
        this.ui = ui;
        this.service = service;
        Button apply = new Button(ui.messages().get("behaviour.small.apply"));
        apply.setOnAction(event -> load());
        limit.setOnAction(event -> load());
        summary.setWrapText(true);
        summary.setText(ui.messages().get("behaviour.small.hint"));
        root = new VBox(8, new HBox(8, new Label(ui.messages().get("behaviour.small.limit")), limit, apply), summary,
                rows);
    }

    public Node node() {
        return root;
    }

    public void show(Optional<SummaryQuery> newQuery) {
        query = newQuery;
        load();
    }

    private void load() {
        long mine = ++request;
        Optional<BigDecimal> typed = limit.amount().filter(value -> value.signum() > 0);
        if (query.isEmpty() || typed.isEmpty()) {
            summary.setText(ui.messages().get("behaviour.small.hint"));
            rows.getChildren().clear();
            return;
        }
        SummaryQuery asked = query.get();
        Money most = new Money(typed.get().setScale(Math.max(asked.currency().getDefaultFractionDigits(), 0),
                RoundingMode.DOWN), asked.currency());
        BackgroundCalls.run(ui.background(), ui.ui(), () -> service.getSmallSpending(asked, most), answer -> {
            if (mine == request) {
                render(answer);
            }
        }, error -> {
            if (mine == request) {
                ErrorVm shown = ErrorMapper.toErrorVm(error);
                summary.setText(new CodeMessages(ui.messages()).describe(shown.code(), shown.params()));
            }
        });
    }

    private void render(SmallSpending spending) {
        double share = spending.spending().signum() > 0
                ? spending.total().amount().doubleValue() * 100 / spending.spending().amount().doubleValue() : 0;
        summary.setText(ui.messages().get("behaviour.small.summary", spending.count(),
                ui.formats().money(spending.total()), Math.round(share)));
        rows.getChildren().setAll(spending.groups().stream().limit(GROUPS_SHOWN).map(this::row).toList());
    }

    private Node row(SmallSpendGroup group) {
        return new BorderPane(null, null, new Label(ui.formats().money(group.total())), null,
                new Label(ui.messages().get("behaviour.small.row", group.description(), group.count())));
    }
}
