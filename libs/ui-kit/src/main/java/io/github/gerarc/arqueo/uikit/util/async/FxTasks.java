package io.github.gerarc.arqueo.uikit.util.async;

import java.util.function.Consumer;
import java.util.function.Supplier;
import javafx.application.Platform;

/** Runs work off the FX thread and delivers its outcome on it. */
public final class FxTasks {

    private FxTasks() {
    }

    /** Runs the supplier on the shared background thread, then calls exactly one callback on the FX thread. */
    public static <T> void run(Supplier<T> background, Consumer<T> onSuccess, Consumer<Throwable> onError) {
        FxExecutors.shared().background().execute(() -> {
            try {
                T result = background.get();
                Platform.runLater(() -> onSuccess.accept(result));
            } catch (RuntimeException | Error e) {
                Platform.runLater(() -> onError.accept(e));
            }
        });
    }
}
