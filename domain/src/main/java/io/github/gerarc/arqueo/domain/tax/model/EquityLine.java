package io.github.gerarc.arqueo.domain.tax.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * One asset or debt at the end of the year. A statement line carries its account and the date its figure is
 * as of; a manual line carries the id of the entry. {@code pesos} is empty when a foreign amount has no TRM yet.
 * The amount is positive for assets and for debts alike (a debt is listed as a debt, not as a negative asset).
 */
public record EquityLine(Optional<UUID> accountId, Optional<UUID> entryId, String label, LocalDate asOf,
        Money original, Optional<BigDecimal> pesos) {

    public EquityLine {
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(entryId, "entryId");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(asOf, "asOf");
        Objects.requireNonNull(original, "original");
        Objects.requireNonNull(pesos, "pesos");
    }
}
