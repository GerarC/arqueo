package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;

/** What a UI plugin contributes to {@code ui.module}: a way to build its module for one window. */
@FunctionalInterface
public interface UiModuleFactory {

    UiModule create(UiContext context);
}
