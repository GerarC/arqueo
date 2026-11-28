package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.presenter;

import io.github.gerarc.arqueo.domain.coverage.api.GetYearOverviewServicePort;
import io.github.gerarc.arqueo.domain.coverage.model.YearOverview;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.mapper.YearOverviewMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel.YearOverviewVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Executor;

/** Loads the overview of one year off the UI thread and keeps the last answer. */
public final class GetYearOverviewPresenter {

    /** What the screen must be able to show. */
    public interface View {

        void showLoading();

        void showYearOverview(YearOverviewVm overview);

        void showError(ErrorVm error);
    }

    private final GetYearOverviewServicePort service;
    private final Executor background;
    private final Executor ui;
    private View view;
    private YearOverviewMapper mapper;
    private YearOverview last;
    private Integer year;
    private Optional<String> institution = Optional.empty();
    private long request;

    public GetYearOverviewPresenter(GetYearOverviewServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** Connects the (new) view and mapper and shows the last answer again, if there is one. */
    public void attach(View newView, YearOverviewMapper newMapper) {
        this.view = Objects.requireNonNull(newView, "view");
        this.mapper = Objects.requireNonNull(newMapper, "mapper");
        if (last != null) {
            view.showYearOverview(mapper.map(last, institution));
        }
    }

    /** Loads another year (all its institutions). */
    public void load(int newYear) {
        load(newYear, Optional.empty());
    }

    /** Loads another year, limited to one institution (by code) when one is given. */
    public void load(int newYear, Optional<String> institutionCode) {
        this.year = newYear;
        this.institution = Objects.requireNonNull(institutionCode, "institutionCode");
        this.last = null;
        reload();
    }

    /** Loads the current year again (for instance after a rename); nothing happens before the first load. */
    public void reload() {
        if (year == null) {
            return;
        }
        int requested = year;
        long mine = ++request;
        if (last == null) {
            view.showLoading();
        }
        BackgroundCalls.run(background, ui, () -> service.getYearOverview(requested), overview -> {
            if (mine == request) {
                last = overview;
                view.showYearOverview(mapper.map(overview, institution));
            }
        }, error -> {
            if (mine == request) {
                view.showError(ErrorMapper.toErrorVm(error));
            }
        });
    }
}
