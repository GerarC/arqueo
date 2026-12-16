package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.presenter;

import io.github.gerarc.arqueo.domain.classification.api.DeleteClassificationRuleServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Deletes one classification rule off the UI thread and reports the outcome to the caller. */
public final class DeleteClassificationRulePresenter {

    private final DeleteClassificationRuleServicePort service;
    private final Executor background;
    private final Executor ui;

    public DeleteClassificationRulePresenter(DeleteClassificationRuleServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void delete(UUID ruleId, Consumer<UUID> onSuccess, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui,
                () -> delete(ruleId),
                onSuccess,
                error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }

    private UUID delete(UUID id) {
        service.deleteClassificationRule(id);
        return id;
    }
}
