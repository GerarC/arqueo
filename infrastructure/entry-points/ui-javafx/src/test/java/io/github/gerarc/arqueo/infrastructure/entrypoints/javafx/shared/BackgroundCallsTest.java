package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BackgroundCallsTest {

    @Test
    void successIsDeliveredOnceOnTheUiExecutorWithTheResult() {
        List<Runnable> background = new ArrayList<>();
        List<Runnable> ui = new ArrayList<>();
        List<String> delivered = new ArrayList<>();

        BackgroundCalls.run(background::add, ui::add, () -> "synthetic answer", delivered::add, error -> {
            throw new AssertionError("no error expected");
        });
        background.forEach(Runnable::run);
        assertThat(delivered).isEmpty();

        ui.forEach(Runnable::run);
        assertThat(delivered).containsExactly("synthetic answer");
    }

    @Test
    void theCallItselfRunsOnlyWhenTheBackgroundExecutorRunsIt() {
        List<Runnable> background = new ArrayList<>();
        List<Runnable> ui = new ArrayList<>();
        int[] calls = {0};

        BackgroundCalls.run(background::add, ui::add, () -> calls[0]++, value -> { }, error -> { });

        assertThat(calls[0]).isZero();
        background.forEach(Runnable::run);
        assertThat(calls[0]).isEqualTo(1);
    }

    @Test
    void runtimeFailureIsDeliveredOnceOnTheUiExecutorToTheErrorCallback() {
        List<Runnable> background = new ArrayList<>();
        List<Runnable> ui = new ArrayList<>();
        List<Throwable> failures = new ArrayList<>();
        IllegalStateException failure = new IllegalStateException("synthetic failure");

        BackgroundCalls.<String>run(background::add, ui::add, () -> {
            throw failure;
        }, value -> {
            throw new AssertionError("no result expected");
        }, failures::add);
        background.forEach(Runnable::run);
        ui.forEach(Runnable::run);

        assertThat(failures).containsExactly(failure);
    }
}
