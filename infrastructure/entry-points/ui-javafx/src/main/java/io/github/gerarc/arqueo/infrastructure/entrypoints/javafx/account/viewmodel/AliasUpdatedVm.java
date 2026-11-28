package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel;

import java.util.UUID;

/** The outcome of a successful rename: the account and the name it is now shown with. */
public record AliasUpdatedVm(UUID accountId, String label) {
}
