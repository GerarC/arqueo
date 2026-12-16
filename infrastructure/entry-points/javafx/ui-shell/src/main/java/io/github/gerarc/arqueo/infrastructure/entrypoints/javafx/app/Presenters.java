package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.app;


import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.UiModuleFactory;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.ShellServices;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi.ViewActionRegistrar;

import java.util.List;
import java.util.concurrent.Executor;

/**
 * The presenters of the window. They outlive the window: a language change builds a new window that attaches to
 * the same presenters, which show their last answers and filters again.
 */
record Presenters(
        ShellServices services,
        List<UiModuleFactory> uiModules,
        ViewActionRegistrar registerViewAction,
        Executor background,
        Executor writer,
        Executor ui) {

    static Presenters create(ShellServices composition, Executor background, Executor writer, Executor ui) {
        return new Presenters(composition, composition.uiModules(), composition::registerViewAction, background, writer, ui);
    }
}
