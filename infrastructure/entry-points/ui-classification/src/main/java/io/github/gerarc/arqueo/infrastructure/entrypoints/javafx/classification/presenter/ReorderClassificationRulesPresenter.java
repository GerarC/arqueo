package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.presenter;

import io.github.gerarc.arqueo.domain.classification.api.ReorderClassificationRulesServicePort;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Reorders the classification rules off the UI thread and reports the outcome to the caller. */
public final class ReorderClassificationRulesPresenter {

    private final ReorderClassificationRulesServicePort service;
    private final Executor background;
    private final Executor ui;

    public ReorderClassificationRulesPresenter(ReorderClassificationRulesServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void reorder(List<UUID> orderedRuleIds, Consumer<Integer> onSuccess, Consumer<ErrorVm> onError) {
        BackgroundCalls.run(background, ui,
                () -> reorder(orderedRuleIds),
                onSuccess,
                error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }

    private Integer reorder(List<UUID> ids) {
        service.reorderClassificationRules(ids);
        return ids.size();
    }
}
