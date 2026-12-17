package io.github.gerarc.arqueo.uikit.component.organism;

import javafx.application.Platform;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.function.Supplier;

/** Lets a worker thread block until something that must run on the FX thread (a dialog) has an answer. */
final class FxCall {

    private FxCall() {
    }

    /** Runs the supplier on the FX thread (directly when already there) and waits for its result. */
    static <T> T onFxThread(Supplier<T> action) {
        if (Platform.isFxApplicationThread()) {
            return action.get();
        }
        CompletableFuture<T> answer = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                answer.complete(action.get());
            } catch (Throwable e) {
                // An Error (not only an exception) must also end the wait, or the worker thread would block forever.
                answer.completeExceptionally(e);
            }
        });
        try {
            return answer.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for the dialog", e);
        } catch (ExecutionException e) {
            throw new IllegalStateException("The dialog failed", e.getCause());
        }
    }
}
