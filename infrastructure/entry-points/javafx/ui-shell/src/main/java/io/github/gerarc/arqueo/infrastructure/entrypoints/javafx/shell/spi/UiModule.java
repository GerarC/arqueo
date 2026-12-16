package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.spi;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiScope;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiViewSlot;

import java.util.List;
import java.util.Map;

/** The views and actions one UI plugin gives a window and how the window keeps them up to date. */
public interface UiModule {

    /** The views this module fills. */
    List<UiViewSlot> views();

    /** Actions other parts of the window can run by id (a window to open, for example); none by default. */
    default Map<String, Runnable> actions() {
        return Map.of();
    }

    /** Whether the module reads its data on every change of the scope, even when none of its views is on screen. */
    default boolean eager() {
        return false;
    }

    /** Connects the module to its data; called once the window is built. */
    void start();

    /** The scope changed (or a view of this module came on screen): read the data again. */
    void load(UiScope scope);

    /** Something the views show may have changed (an import, a rule): read the same scope again. */
    default void refresh() {
    }
}
