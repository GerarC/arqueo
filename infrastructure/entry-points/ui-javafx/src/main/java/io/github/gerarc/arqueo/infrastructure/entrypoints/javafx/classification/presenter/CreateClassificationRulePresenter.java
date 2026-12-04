package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.presenter;

import io.github.gerarc.arqueo.domain.classification.api.CreateClassificationRuleServicePort;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRuleDraft;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Creates one classification rule off the UI thread and reports the outcome to the caller. */
public final class CreateClassificationRulePresenter {

    private final System.Logger log = System.getLogger(CreateClassificationRulePresenter.class.getName());
    private final CreateClassificationRuleServicePort service;
    private final Executor background;
    private final Executor ui;

    public CreateClassificationRulePresenter(CreateClassificationRuleServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void create(ClassificationRuleDraft draft, Consumer<ClassificationRule> onSuccess, Consumer<ErrorVm> onError) {
        log.log(System.Logger.Level.DEBUG, "Create classification rule requested");
        BackgroundCalls.run(background, ui,
                () -> service.createClassificationRule(draft),
                onSuccess,
                error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }
}
