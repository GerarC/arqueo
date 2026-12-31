package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.presenter;

import io.github.gerarc.arqueo.domain.analytics.api.GetCardReportServicePort;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.mapper.CardsMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.cards.model.CardsView;

import java.util.List;
import java.util.function.Consumer;
import io.github.gerarc.arqueo.domain.analytics.model.CardSnapshot;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Executor;

public final class GetCardReportPresenter {

    private final GetCardReportServicePort service;
    private final CardsMapper mapper;
    private final Executor background;
    private final Executor ui;
    private CardsView view;
    private Optional<SummaryQuery> query = Optional.empty();
    private long request;
    private Consumer<List<CardSnapshot>> listener = answer -> { };

    public GetCardReportPresenter(GetCardReportServicePort service, CardsMapper mapper, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.mapper = Objects.requireNonNull(mapper, "mapper");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** Is told every answer, besides the view. */
    public void onAnswer(Consumer<List<CardSnapshot>> listener) {
        this.listener = listener;
    }

    public void attach(CardsView newView) {
        this.view = Objects.requireNonNull(newView, "view");
    }

    /** The filters changed; empty while there is no currency or period yet. */
    public void load(Optional<SummaryQuery> newQuery) {
        this.query = newQuery;
        refresh();
    }

    public void refresh() {
        long mine = ++request;
        if (view == null) {
            return;
        }
        if (query.isEmpty()) {
            view.showNoCurrency();
            return;
        }
        SummaryQuery asked = query.get();
        view.showLoading();
        BackgroundCalls.run(background, ui, () -> service.getCardReport(asked), answer -> {
            if (mine == request) {
                listener.accept(answer);
                view.showCards(answer.stream().map(mapper::card).toList());
            }
        }, error -> {
            if (mine == request) {
                view.showError(ErrorMapper.toErrorVm(error));
            }
        });
    }
}
