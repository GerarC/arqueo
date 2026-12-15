package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.model;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationRuleDraft;

import java.util.function.Consumer;

/** Saves a draft; calls {@code onDone} when it was saved and {@code onError} with the text of the error. */
@FunctionalInterface
public interface Submitter {
    void submit(ClassificationRuleDraft draft, Runnable onDone, Consumer<String> onError);
}
