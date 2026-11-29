package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.presenter;

import io.github.gerarc.arqueo.domain.movement.api.GetMovementDetailServicePort;
import io.github.gerarc.arqueo.domain.movement.model.MovementDetail;
import io.github.gerarc.arqueo.domain.movement.model.MovementDetailQuery;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.mapper.MovementDetailMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.viewmodel.MovementDetailVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Executor;

/** Loads the detail of one movement off the UI thread; an older answer never replaces a newer request. */
public final class GetMovementDetailPresenter {

    /** What the screen must be able to show. */
    public interface View {

        void showLoading();

        void showDetail(MovementDetailVm detail);

        void showNotFound();

        void showError(ErrorVm error);
    }

    private final GetMovementDetailServicePort service;
    private final Executor background;
    private final Executor ui;
    private View view;
    private MovementDetailMapper mapper;
    private MovementDetail last;
    private long request;

    public GetMovementDetailPresenter(GetMovementDetailServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** Connects the (new) view and mapper and shows the last detail again, if there is one. */
    public void attach(View newView, MovementDetailMapper newMapper) {
        this.view = Objects.requireNonNull(newView, "view");
        this.mapper = Objects.requireNonNull(newMapper, "mapper");
        if (last != null) {
            view.showDetail(mapper.map(last));
        }
    }

    /** Loads the detail of a movement. */
    public void load(MovementDetailQuery query) {
        long mine = ++request;
        if (view == null) {
            return;
        }
        view.showLoading();
        BackgroundCalls.run(background, ui, () -> service.getMovementDetail(query), (Optional<MovementDetail> found) -> {
            if (mine != request) {
                return;
            }
            if (found.isEmpty()) {
                last = null;
                view.showNotFound();
            } else {
                last = found.get();
                view.showDetail(mapper.map(last));
            }
        }, error -> {
            if (mine == request) {
                view.showError(ErrorMapper.toErrorVm(error));
            }
        });
    }

    /** Forgets the last detail (the inspector was closed). */
    public void clear() {
        request++;
        last = null;
    }
}
