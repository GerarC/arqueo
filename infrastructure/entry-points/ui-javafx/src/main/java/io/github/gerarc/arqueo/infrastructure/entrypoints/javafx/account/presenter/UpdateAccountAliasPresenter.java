package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.presenter;

import io.github.gerarc.arqueo.domain.account.api.UpdateAccountAliasServicePort;
import io.github.gerarc.arqueo.domain.account.model.UpdateAccountAliasCommand;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.mapper.AccountLabelMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.AliasUpdatedVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Executor;

/** Renames an account (sets or removes its alias) off the UI thread and reports the outcome to its view. */
public final class UpdateAccountAliasPresenter {

    /** What the screen must be able to show. */
    public interface View {

        void aliasUpdated(AliasUpdatedVm updated);

        void aliasFailed(ErrorVm error);
    }

    private final UpdateAccountAliasServicePort service;
    private final Executor background;
    private final Executor ui;
    private View view;
    private AccountLabelMapper mapper;

    public UpdateAccountAliasPresenter(UpdateAccountAliasServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    /** Connects the (new) view; call again after the window is rebuilt, for instance on a language change. */
    public void attach(View newView, AccountLabelMapper newMapper) {
        this.view = Objects.requireNonNull(newView, "view");
        this.mapper = Objects.requireNonNull(newMapper, "mapper");
    }

    /** An empty or blank text removes the alias. */
    public void rename(UUID accountId, String text) {
        Optional<String> alias = Optional.ofNullable(text).map(String::strip).filter(value -> !value.isEmpty());
        BackgroundCalls.run(background, ui,
                () -> service.updateAccountAlias(new UpdateAccountAliasCommand(accountId, alias)),
                summary -> view.aliasUpdated(new AliasUpdatedVm(summary.accountId(),
                        mapper.label(summary.alias(), summary.account()))),
                error -> view.aliasFailed(ErrorMapper.toErrorVm(error)));
    }
}
