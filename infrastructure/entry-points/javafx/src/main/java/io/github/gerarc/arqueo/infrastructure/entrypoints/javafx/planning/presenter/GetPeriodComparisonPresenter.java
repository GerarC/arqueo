package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.presenter;

import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.classification.api.ListCategoriesServicePort;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.planning.api.GetPeriodComparisonServicePort;
import io.github.gerarc.arqueo.domain.planning.model.ComparisonMode;
import io.github.gerarc.arqueo.domain.planning.model.PeriodComparison;
import io.github.gerarc.arqueo.domain.planning.model.PeriodComparisonQuery;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.mapper.ComparisonMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.model.ComparisonView;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;

import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executor;

/** Loads the comparison of a range with an earlier one off the UI thread and keeps the last answer. */
public final class GetPeriodComparisonPresenter {

    private record Loaded(PeriodComparison comparison, List<Category> categories) {
    }

    private final GetPeriodComparisonServicePort service;
    private final ListCategoriesServicePort categories;
    private final Executor background;
    private final Executor ui;
    private ComparisonView view;
    private ComparisonMapper mapper;
    private Currency currency;
    private DateRange range;
    private Set<UUID> accounts = Set.of();
    private ComparisonMode mode = ComparisonMode.PREVIOUS_PERIOD;
    private Loaded last;
    private long request;

    public GetPeriodComparisonPresenter(GetPeriodComparisonServicePort service, ListCategoriesServicePort categories,
            Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.categories = Objects.requireNonNull(categories, "categories");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** Connects the (new) view and mapper and shows the last answer again, if there is one. */
    public void attach(ComparisonView newView, ComparisonMapper newMapper) {
        this.view = Objects.requireNonNull(newView, "view");
        this.mapper = Objects.requireNonNull(newMapper, "mapper");
        if (last != null) {
            view.showComparison(mapper.map(last.comparison(), last.categories()));
        }
    }

    public ComparisonMode mode() {
        return mode;
    }

    /** Loads the comparison of the currency (null: none chosen), range and accounts (empty: all). */
    public void load(Currency newCurrency, DateRange newRange, Set<UUID> newAccounts) {
        this.accounts = Set.copyOf(newAccounts);
        this.currency = newCurrency;
        this.range = newRange;
        run();
    }

    /** Changes the period the range is compared with and loads again. */
    public void changeMode(ComparisonMode newMode) {
        if (newMode != mode) {
            this.mode = Objects.requireNonNull(newMode, "mode");
            run();
        }
    }

    private void run() {
        long mine = ++request;
        if (view == null) {
            return;
        }
        if (currency == null || range == null) {
            last = null;
            view.showNoCurrency();
            return;
        }
        PeriodComparisonQuery query = new PeriodComparisonQuery(new SummaryQuery(currency, range, accounts), mode);
        view.showLoading();
        BackgroundCalls.run(background, ui,
                () -> new Loaded(service.getPeriodComparison(query), categories.listCategories()), loaded -> {
                    if (mine == request) {
                        last = loaded;
                        view.showComparison(mapper.map(loaded.comparison(), loaded.categories()));
                    }
                }, error -> {
                    if (mine == request) {
                        view.showError(ErrorMapper.toErrorVm(error));
                    }
                });
    }
}
