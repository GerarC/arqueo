package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.presenter;

import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.classification.api.ListCategoriesServicePort;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.profile.api.GetFinancialProfileServicePort;
import io.github.gerarc.arqueo.domain.profile.model.FinancialProfile;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.mapper.ProfileMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;

import java.util.*;
import java.util.concurrent.Executor;

/** Loads the financial profile of one currency and range off the UI thread and keeps the last answer. */
public final class GetFinancialProfilePresenter {

    private record Loaded(FinancialProfile profile, List<Category> categories) {
    }

    private final GetFinancialProfileServicePort service;
    private final ListCategoriesServicePort categories;
    private final Executor background;
    private final Executor ui;
    private View view;
    private ProfileMapper mapper;
    private Currency currency;
    private DateRange range;
    private Set<UUID> accounts = Set.of();
    private Loaded last;
    private long request;
    private SummaryQuery inFlight;

    public GetFinancialProfilePresenter(GetFinancialProfileServicePort service, ListCategoriesServicePort categories,
            Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.categories = Objects.requireNonNull(categories, "categories");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** Connects the (new) view and mapper and shows the last answer again, if there is one. */
    public void attach(View newView, ProfileMapper newMapper) {
        this.view = Objects.requireNonNull(newView, "view");
        this.mapper = Objects.requireNonNull(newMapper, "mapper");
        if (last != null) {
            view.showProfile(mapper.map(last.profile(), last.categories()));
        }
    }

    /** Loads the profile of the currency (null: none chosen), range and accounts (empty: all). */
    public void load(Currency newCurrency, DateRange newRange, Set<UUID> newAccounts) {
        this.accounts = Set.copyOf(newAccounts);
        this.currency = newCurrency;
        this.range = newRange;
        // The scope often changes twice in a row to the same value while the first answer is still on its way.
        if (currency != null && range != null && view != null
                && new SummaryQuery(currency, range, accounts).equals(inFlight)) {
            return;
        }
        run();
    }

    /** Loads the same currency and range again. */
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
            inFlight = null;
            view.showNoCurrency();
            return;
        }
        SummaryQuery query = new SummaryQuery(currency, range, accounts);
        inFlight = query;
        view.showLoading();
        BackgroundCalls.run(background, ui,
                () -> new Loaded(service.getFinancialProfile(query), categories.listCategories()), loaded -> {
                    if (mine == request) {
                        inFlight = null;
                        last = loaded;
                        view.showProfile(mapper.map(loaded.profile(), loaded.categories()));
                    }
                }, error -> {
                    if (mine == request) {
                        inFlight = null;
                        view.showError(ErrorMapper.toErrorVm(error));
                    }
                });
    }
}
