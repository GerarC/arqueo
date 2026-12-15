package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel;

import io.github.gerarc.arqueo.domain.planning.model.BudgetStatus;

import java.util.UUID;

/** One budget with what was spent against it; the category label is already resolved. */
public record BudgetVm(UUID id, UUID categoryId, String categoryLabel, double cap, double spent, double share,
        BudgetStatus status) {
}
