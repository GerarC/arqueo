package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.presenter;

import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.classification.api.ListCategoriesServicePort;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.planning.api.ListBudgetProgressServicePort;
import io.github.gerarc.arqueo.domain.planning.model.BudgetReport;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.mapper.BudgetsMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.model.BudgetsView;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;

import java.util.Currency;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executor;

/** Loads the budgets of one currency, evaluated on the latest month of the range, and keeps the last answer. */
public final class ListBudgetProgressPresenter {

    private record Loaded(BudgetReport report, List<Category> categories) {
    }

    private final ListBudgetProgressServicePort service;
    private final ListCategoriesServicePort categories;
    private final Executor background;
    private final Executor ui;
    private BudgetsView view;
    private BudgetsMapper mapper;
    private Currency currency;
    private DateRange range;
    private Set<UUID> accounts = Set.of();
    private Loaded last;
    private long request;

    public ListBudgetProgressPresenter(ListBudgetProgressServicePort service, ListCategoriesServicePort categories,
            Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.categories = Objects.requireNonNull(categories, "categories");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** Connects the (new) view and mapper and shows the last answer again, if there is one. */
    public void attach(BudgetsView newView, BudgetsMapper newMapper) {
        this.view = Objects.requireNonNull(newView, "view");
        this.mapper = Objects.requireNonNull(newMapper, "mapper");
        if (last != null) {
            view.showBudgets(mapper.map(last.report(), last.categories()));
        }
    }

    /** Loads the budgets of the currency (null: none chosen), range and accounts (empty: all). */
    public void load(Currency newCurrency, DateRange newRange, Set<UUID> newAccounts) {
        this.accounts = Set.copyOf(newAccounts);
        this.currency = newCurrency;
        this.range = newRange;
        run();
    }

    /** Loads the same currency and range again (after a budget was saved or deleted). */
    public void refresh() {
        run();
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
        SummaryQuery query = new SummaryQuery(currency, range, accounts);
        view.showLoading();
        BackgroundCalls.run(background, ui,
                () -> new Loaded(service.listBudgetProgress(query), categories.listCategories()), loaded -> {
                    if (mine == request) {
                        last = loaded;
                        view.showBudgets(mapper.map(loaded.report(), loaded.categories()));
                    }
                }, error -> {
                    if (mine == request) {
                        view.showError(ErrorMapper.toErrorVm(error));
                    }
                });
    }
}
