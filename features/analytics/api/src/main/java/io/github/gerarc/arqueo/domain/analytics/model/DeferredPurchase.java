package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

/** A purchase the card still has to collect, as its last statement prints it. */
public record DeferredPurchase(
        LocalDate date,
        String description,
        Money value,
        Optional<Integer> installment,
        Optional<Integer> installments,
        Money pending,
        Optional<BigDecimal> monthlyRate,
        Optional<BigDecimal> annualRate) {
}
