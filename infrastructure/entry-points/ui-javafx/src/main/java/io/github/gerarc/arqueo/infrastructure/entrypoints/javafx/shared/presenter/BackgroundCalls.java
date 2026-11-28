package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter;

import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Runs a call on the background executor and delivers exactly one outcome on the UI executor. */
public final class BackgroundCalls {

    private BackgroundCalls() {
    }

    public static <T> void run(Executor background, Executor ui, Supplier<T> call, Consumer<T> onSuccess,
            Consumer<Throwable> onError) {
        background.execute(() -> {
            try {
                T result = call.get();
                ui.execute(() -> onSuccess.accept(result));
            } catch (RuntimeException e) {
                ui.execute(() -> onError.accept(e));
            }
        });
    }
}
