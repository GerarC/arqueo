package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.presenter;

import io.github.gerarc.arqueo.domain.portfolio.api.GetPortfolioServicePort;
import io.github.gerarc.arqueo.domain.portfolio.model.Portfolio;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.mapper.PortfolioMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model.View;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Executor;

/** Loads the portfolio off the UI thread and keeps the last answer. */
public final class GetPortfolioPresenter {

    private final GetPortfolioServicePort service;
    private final Executor background;
    private final Executor ui;
    private View view;
    private PortfolioMapper mapper;
    private Optional<Portfolio> last = Optional.empty();
    private boolean loaded;
    private long request;
    private boolean loading;

    public GetPortfolioPresenter(GetPortfolioServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** Connects the (new) view and mapper and shows the last answer again, if there is one. */
    public void attach(View newView, PortfolioMapper newMapper) {
        this.view = Objects.requireNonNull(newView, "view");
        this.mapper = Objects.requireNonNull(newMapper, "mapper");
        if (loaded) {
            show(last);
        }
    }

    /** Reads the portfolio the first time only: the scope of the window does not change what it shows. */
    public void loadOnce() {
        if (!loaded && !loading) {
            load();
        }
    }

    /** Reads the portfolio again; only the newest answer is shown. */
    public void load() {
        long mine = ++request;
        if (view == null) {
            return;
        }
        loading = true;
        view.showLoading();
        BackgroundCalls.run(background, ui, service::getPortfolio, portfolio -> {
            if (mine == request) {
                loading = false;
                last = portfolio;
                loaded = true;
                show(portfolio);
            }
        }, error -> {
            if (mine == request) {
                loading = false;
                view.showError(ErrorMapper.toErrorVm(error));
            }
        });
    }

    private void show(Optional<Portfolio> portfolio) {
        if (portfolio.isEmpty()) {
            view.showEmpty();
        } else {
            view.showPortfolio(mapper.map(portfolio.get()));
        }
    }
}
