package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel;

import java.util.Optional;
import java.util.UUID;

/** The outcome of a successful link change: the account and the account it now continues, if any. */
public record LinkUpdatedVm(UUID accountId, Optional<UUID> previousAccountId) {
}
