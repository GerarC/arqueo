package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.profile.model;

import java.util.UUID;
import java.util.Optional;
/** Spending of one category, with its label already resolved. */
public record CategoryVm(Optional<UUID> categoryId, String label, double amount, double share) {
}
