package io.github.gerarc.arqueo.domain.planning.model;

import io.github.gerarc.arqueo.domain.shared.model.DomainEvent;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;

/** A budget crossed its monthly cap. Told once per crossing. */
public record BudgetExceededEvent(UUID budgetId, UUID categoryId, YearMonth month, String currency, BigDecimal spent,
        BigDecimal cap) implements DomainEvent {
}
