package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.presenter;

import io.github.gerarc.arqueo.domain.coverage.api.ListYearsServicePort;
import io.github.gerarc.arqueo.domain.coverage.model.YearEntry;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.mapper.NavigationMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavigationVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executor;

/** Loads the years and accounts of the history off the UI thread and keeps the last answer. */
public final class ListYearsPresenter {

    /** What the screen must be able to show. */
    public interface View {

        void showNavigation(NavigationVm navigation);

        void showError(ErrorVm error);
    }

    private final ListYearsServicePort service;
    private final Executor background;
    private final Executor ui;
    private View view;
    private NavigationMapper mapper;
    private List<YearEntry> last;

    public ListYearsPresenter(ListYearsServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** Connects the (new) view and mapper and shows the last answer again, if there is one. */
    public void attach(View newView, NavigationMapper newMapper) {
        this.view = Objects.requireNonNull(newView, "view");
        this.mapper = Objects.requireNonNull(newMapper, "mapper");
        if (last != null) {
            view.showNavigation(mapper.map(last));
        }
    }

    public void load() {
        BackgroundCalls.run(background, ui, service::listYears, entries -> {
            last = entries;
            view.showNavigation(mapper.map(entries));
        }, error -> view.showError(ErrorMapper.toErrorVm(error)));
    }
}
