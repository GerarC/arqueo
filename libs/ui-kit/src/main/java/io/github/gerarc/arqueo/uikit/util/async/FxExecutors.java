package io.github.gerarc.arqueo.uikit.util.async;

import javafx.application.Platform;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Where work runs: slow work goes to one background daemon thread and its results are applied on the JavaFX
 * application thread. Nothing slow may run on the FX thread.
 */
public final class FxExecutors implements AutoCloseable {

    private static final FxExecutors SHARED = new FxExecutors("uikit-background");

    private final ExecutorService background;

    public FxExecutors(String threadName) {
        this.background = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, threadName);
            thread.setDaemon(true);
            return thread;
        });
    }

    /** A process-wide instance for callers that do not need their own thread. */
    public static FxExecutors shared() {
        return SHARED;
    }

    /** The single background thread. */
    public Executor background() {
        return background;
    }

    /** The JavaFX application thread. */
    public Executor ui() {
        return Platform::runLater;
    }

    @Override
    public void close() {
        background.shutdownNow();
    }
}
