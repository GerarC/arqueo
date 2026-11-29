package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.presenter;

import io.github.gerarc.arqueo.domain.account.api.LinkPreviousAccountServicePort;
import io.github.gerarc.arqueo.domain.account.model.LinkPreviousAccountCommand;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.LinkUpdatedVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Executor;

/** Links an account to its previous account (or removes the link) off the UI thread and reports the outcome. */
public final class LinkPreviousAccountPresenter {

    /** What the screen must be able to show. */
    public interface View {

        void linkUpdated(LinkUpdatedVm updated);

        void linkFailed(ErrorVm error);
    }

    private final LinkPreviousAccountServicePort service;
    private final Executor background;
    private final Executor ui;
    private View view;

    public LinkPreviousAccountPresenter(LinkPreviousAccountServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** Connects the (new) view; call again after the window is rebuilt, for instance on a language change. */
    public void attach(View newView) {
        this.view = Objects.requireNonNull(newView, "view");
    }

    /** An empty previous account removes the link. */
    public void link(UUID accountId, Optional<UUID> previousAccountId) {
        BackgroundCalls.run(background, ui,
                () -> service.linkPreviousAccount(new LinkPreviousAccountCommand(accountId, previousAccountId)),
                summary -> view.linkUpdated(new LinkUpdatedVm(summary.accountId(), summary.previousAccountId())),
                error -> view.linkFailed(ErrorMapper.toErrorVm(error)));
    }
}
