package io.github.gerarc.arqueo.domain.profile.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * What was spent in one category. The amount is positive. The share is a fraction of the total spending (0.1234 is
 * 12.34 %). An empty category id means the movements have no category.
 */
public record CategorySpend(Optional<UUID> categoryId, Money amount, BigDecimal share) {

    public CategorySpend {
        Objects.requireNonNull(categoryId, "categoryId");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(share, "share");
    }
}
