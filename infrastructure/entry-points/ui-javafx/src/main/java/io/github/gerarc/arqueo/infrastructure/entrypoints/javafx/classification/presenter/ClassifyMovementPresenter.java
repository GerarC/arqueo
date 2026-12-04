package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.presenter;

import io.github.gerarc.arqueo.domain.classification.api.ClassifyMovementServicePort;
import io.github.gerarc.arqueo.domain.classification.model.ClassifyMovementCommand;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.ErrorMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Classifies (or clears) one movement by hand off the UI thread and reports the outcome to the caller. */
public final class ClassifyMovementPresenter {

    private final System.Logger log = System.getLogger(ClassifyMovementPresenter.class.getName());
    private final ClassifyMovementServicePort service;
    private final Executor background;
    private final Executor ui;

    public ClassifyMovementPresenter(ClassifyMovementServicePort service, Executor background, Executor ui) {
        this.service = Objects.requireNonNull(service, "service");
        this.background = Objects.requireNonNull(background, "background");
        this.ui = Objects.requireNonNull(ui, "ui");
    }

    public void classify(ClassifyMovementCommand command, Consumer<UUID> onSuccess, Consumer<ErrorVm> onError) {
        log.log(System.Logger.Level.DEBUG, "Classify movement requested");
        BackgroundCalls.run(background, ui,
                () -> classify(command),
                onSuccess,
                error -> onError.accept(ErrorMapper.toErrorVm(error)));
    }

    private UUID classify(ClassifyMovementCommand command) {
        service.classifyMovement(command);
        return command.movementId();
    }
}
