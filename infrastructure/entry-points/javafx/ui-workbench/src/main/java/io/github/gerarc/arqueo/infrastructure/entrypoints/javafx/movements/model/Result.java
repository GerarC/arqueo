package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.model;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;

import java.nio.file.Path;

/** What the screen is told when the export ends. */
public interface Result {

    void exported(Path file, int rows);

    void failed(ErrorVm error);
}
