package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.balance.controller.component;

import java.util.concurrent.CompletableFuture;

/** A one-shot future for the next answer of a presenter (used by the startup check). */
public final class ResultWaiter {

    private CompletableFuture<Void> expected;

    /** A future that completes with the next answer. */
    public CompletableFuture<Void> expect() {
        expected = new CompletableFuture<>();
        return expected;
    }

    /** Completes the waiting future, if any: normally when the error is null, exceptionally otherwise. */
    public void complete(Throwable error) {
        CompletableFuture<Void> waiting = expected;
        if (waiting != null) {
            expected = null;
            if (error == null) {
                waiting.complete(null);
            } else {
                waiting.completeExceptionally(error);
            }
        }
    }
}
