package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One row of the holdings table; the figures the statement does not print are null. */
public record HoldingVm(
        String kindLabel,
        String label,
        LocalDate acquiredOn,
        BigDecimal quantity,
        BigDecimal costPrice,
        BigDecimal unitPrice,
        BigDecimal value,
        BigDecimal invested,
        BigDecimal gain,
        BigDecimal gainPercent,
        BigDecimal share) {
}
