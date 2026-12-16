package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel;

import java.util.UUID;

/** An account as the screens show it: its id, the name to display and the longer text for a tooltip. */
public record AccountRef(UUID accountId, String label, String tooltip) {
}
