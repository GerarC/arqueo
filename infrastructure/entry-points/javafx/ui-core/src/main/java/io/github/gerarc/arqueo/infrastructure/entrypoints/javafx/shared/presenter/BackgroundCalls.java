package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter;

import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Runs a call on the background executor and delivers exactly one outcome on the UI executor. With the level DEBUG it
 * logs, per call, how long it waited for a free thread, how long the call took, how long the result waited for the UI
 * thread and how long showing it took (class names and milliseconds only).
 */
public final class BackgroundCalls {

    private static final System.Logger LOG = System.getLogger(BackgroundCalls.class.getName());

    private BackgroundCalls() {
    }

    public static <T> void run(Executor background, Executor ui, Supplier<T> call, Consumer<T> onSuccess,
            Consumer<Throwable> onError) {
        if (!LOG.isLoggable(System.Logger.Level.DEBUG)) {
            background.execute(() -> {
                try {
                    T result = call.get();
                    ui.execute(() -> onSuccess.accept(result));
                } catch (RuntimeException e) {
                    ui.execute(() -> onError.accept(e));
                }
            });
            return;
        }
        String caller = StackWalker.getInstance().walk(frames -> frames.skip(1).findFirst().orElseThrow()
                .getClassName());
        String name = caller.substring(caller.lastIndexOf('.') + 1);
        long submitted = System.nanoTime();
        background.execute(() -> {
            long started = System.nanoTime();
            try {
                T result = call.get();
                long called = System.nanoTime();
                ui.execute(() -> {
                    long shown = System.nanoTime();
                    onSuccess.accept(result);
                    LOG.log(System.Logger.Level.DEBUG, "{0}: queue {1} ms, call {2} ms, wait for UI {3} ms, show {4} ms",
                            name, millis(submitted, started), millis(started, called), millis(called, shown),
                            millis(shown, System.nanoTime()));
                });
            } catch (RuntimeException e) {
                ui.execute(() -> onError.accept(e));
            }
        });
    }

    private static long millis(long from, long to) {
        return (to - from) / 1_000_000;
    }
}
