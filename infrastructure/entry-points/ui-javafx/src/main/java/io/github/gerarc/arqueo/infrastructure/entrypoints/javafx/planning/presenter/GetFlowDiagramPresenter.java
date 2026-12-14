package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.presenter;

import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.classification.api.ListCategoriesServicePort;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.planning.api.GetFlowDiagramServicePort;
import io.github.gerarc.arqueo.domain.planning.model.FlowDiagram;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.mapper.FlowMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.model.FlowView;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;

import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executor;

/** Loads the flow diagram of one currency and range off the UI thread and keeps the last answer. */
public final class GetFlowDiagramPresenter {

    private record Loaded(FlowDiagram diagram, List<Category> categories) {
    }

    private final GetFlowDiagramServicePort service;
    private final ListCategoriesServicePort categories;
    private final Executor background;
    private final Executor ui;
    private FlowView view;
    private FlowMapper mapper;
    private Currency currency;
    private DateRange range;
    private Set<UUID> accounts = Set.of();
    private Loaded last;
    private long request;

    public GetFlowDiagramPresenter(GetFlowDiagramServicePort service, ListCategoriesServicePort categories,
            Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.categories = Objects.requireNonNull(categories, "categories");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** Connects the (new) view and mapper and shows the last answer again, if there is one. */
    public void attach(FlowView newView, FlowMapper newMapper) {
        this.view = Objects.requireNonNull(newView, "view");
        this.mapper = Objects.requireNonNull(newMapper, "mapper");
        if (last != null) {
            view.showFlow(mapper.map(last.diagram(), last.categories()));
        }
    }

    /** Loads the diagram of the currency (null: none chosen), range and accounts (empty: all). */
    public void load(Currency newCurrency, DateRange newRange, Set<UUID> newAccounts) {
        this.accounts = Set.copyOf(newAccounts);
        this.currency = newCurrency;
        this.range = newRange;
        long mine = ++request;
        if (view == null) {
            return;
        }
        if (currency == null || range == null) {
            last = null;
            view.showNoCurrency();
            return;
        }
        SummaryQuery query = new SummaryQuery(currency, range, accounts);
        view.showLoading();
        BackgroundCalls.run(background, ui,
                () -> new Loaded(service.getFlowDiagram(query), categories.listCategories()), loaded -> {
                    if (mine == request) {
                        last = loaded;
                        view.showFlow(mapper.map(loaded.diagram(), loaded.categories()));
                    }
                }, error -> {
                    if (mine == request) {
                        view.showError(ErrorMapper.toErrorVm(error));
                    }
                });
    }
}
