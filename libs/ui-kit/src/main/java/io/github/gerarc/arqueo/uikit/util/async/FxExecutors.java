package io.github.gerarc.arqueo.uikit.util.async;

import javafx.application.Platform;

import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Where work runs: reads go to a small pool of background daemon threads (several at once), writes to one writer
 * thread (one at a time), and the results are applied on the JavaFX application thread. Nothing slow may run on the FX
 * thread. The database allows many readers beside one writer (WAL), so a slow read no longer holds up the others.
 */
public final class FxExecutors implements AutoCloseable {

    private static final FxExecutors SHARED = new FxExecutors("uikit-background");

    private static final int READERS = 4;

    private final ExecutorService background;
    private final ExecutorService writer;

    public FxExecutors(String threadName) {
        AtomicInteger counter = new AtomicInteger();
        this.background = Executors.newFixedThreadPool(READERS, runnable -> {
            Thread thread = new Thread(runnable, threadName + "-read-" + counter.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        });
        this.writer = Executors.newSingleThreadExecutor(runnable -> {
            Thread thread = new Thread(runnable, threadName + "-write");
            thread.setDaemon(true);
            return thread;
        });
    }

    /** A process-wide instance for callers that do not need their own thread. */
    public static FxExecutors shared() {
        return SHARED;
    }

    /** The pool that runs reads, several at once. */
    public Executor background() {
        return background;
    }

    /** The one thread that runs writes, so they never overlap. */
    public Executor writer() {
        return writer;
    }

    /** The JavaFX application thread. */
    public Executor ui() {
        return Platform::runLater;
    }

    @Override
    public void close() {
        background.shutdownNow();
        writer.shutdownNow();
    }
}
