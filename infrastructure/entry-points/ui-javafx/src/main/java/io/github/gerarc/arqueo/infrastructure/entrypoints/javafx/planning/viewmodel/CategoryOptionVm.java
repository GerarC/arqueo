package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel;

import java.util.UUID;

/** An expense category the user can set a budget for. */
public record CategoryOptionVm(UUID id, String label) {
}
