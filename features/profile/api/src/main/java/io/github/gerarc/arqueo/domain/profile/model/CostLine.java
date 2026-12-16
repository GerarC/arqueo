package io.github.gerarc.arqueo.domain.profile.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.util.Objects;

/** What a kind of financial cost (a fee, a tax, card interest) added up to. The amount is positive. */
public record CostLine(TransactionType type, Money amount) {

    public CostLine {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(amount, "amount");
    }
}
