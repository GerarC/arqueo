package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.controller;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.mapper.BalanceMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.presenter.GetBalanceHistoryPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.viewmodel.BalanceVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.viewmodel.BalanceVm.PointVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.organism.LineChartView;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** The balance line of one account over one year. The logic lives in the {@link GetBalanceHistoryPresenter}. */
public final class BalanceChartController implements GetBalanceHistoryPresenter.View {

    private final Messages messages;
    private final CodeMessages codes;
    private final BalanceMapper mapper;
    private final GetBalanceHistoryPresenter presenter;
    private final LineChartView chart;
    private final EmptyState empty;
    private final VBox notice = new VBox(6);
    private final Label stats = new Label();
    private final Label count = new Label();
    private final StackPane content = new StackPane();
    private final VBox root = new VBox(8);
    private final Map<LocalDate, String> balanceTexts = new HashMap<>();
    private CompletableFuture<Void> expected;

    public BalanceChartController(Messages messages, DisplayFormats formats, BalanceMapper mapper,
            GetBalanceHistoryPresenter presenter) {
        this.messages = messages;
        this.codes = new CodeMessages(messages);
        this.mapper = mapper;
        this.presenter = presenter;
        chart = new LineChartView(messages.get("balance.axis.date"), messages.get("balance.axis.balance"),
                formats::date, (name, date, value) -> messages.get("balance.tooltip", formats.date(date),
                        balanceTexts.getOrDefault(date, "")));
        empty = new EmptyState(messages.get("balance.empty"), messages.get("balance.empty.hint"));
        stats.getStyleClass().add("uk-muted");
        count.getStyleClass().add("uk-muted");
        FlowPane summary = new FlowPane(16, 4, stats, count);
        VBox.setVgrow(content, Priority.ALWAYS);
        root.getChildren().addAll(notice, summary, content);
    }

    public Region root() {
        return root;
    }

    /** Connects to the presenter and shows its last answer again. */
    public void start() {
        presenter.attach(this, mapper);
    }

    public void load(UUID accountId, String accountLabel, int year) {
        presenter.load(accountId, accountLabel, year);
    }

    public void refresh() {
        presenter.refresh();
    }

    public void relabel(String accountLabel) {
        presenter.relabel(accountLabel);
    }

    /** A future that completes with the next answer of the presenter (used by the startup check). */
    public CompletableFuture<Void> expectResult() {
        expected = new CompletableFuture<>();
        return expected;
    }

    @Override
    public void showLoading() {
        count.setText(messages.get("app.loading"));
    }

    @Override
    public void showBalance(BalanceVm balance) {
        notice.getChildren().clear();
        count.setText(balance.pointsText());
        if (balance.empty()) {
            stats.setText("");
            content.getChildren().setAll(empty);
        } else {
            balanceTexts.clear();
            balance.points().forEach(point -> balanceTexts.put(point.date(), point.balanceText()));
            stats.setText(messages.get("balance.range", balance.minText(), balance.maxText()));
            chart.setSeries(List.of(new LineChartView.Series(balance.seriesName(), balance.points().stream()
                    .map(this::point).toList())));
            content.getChildren().setAll(chart);
        }
        complete(null);
    }

    @Override
    public void showError(ErrorVm error) {
        stats.setText("");
        count.setText("");
        content.getChildren().setAll(empty);
        String text = codes.describe(error.code(), error.params());
        notice.getChildren().setAll(new Banner(Tone.DANGER, messages.get("balance.loadError", text)));
        complete(new IllegalStateException(text));
    }

    private LineChartView.Point point(PointVm point) {
        return new LineChartView.Point(point.date(), point.plotted());
    }

    private void complete(Throwable error) {
        CompletableFuture<Void> waiting = expected;
        if (waiting != null) {
            expected = null;
            if (error == null) {
                waiting.complete(null);
            } else {
                waiting.completeExceptionally(error);
            }
        }
    }
}
