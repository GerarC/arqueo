package io.github.gerarc.arqueo.domain.audit.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Several distinct movements of one account with the same date and amount: they may be one movement read twice.
 *
 * @param accountId   the account
 * @param date        booking date
 * @param amount      signed amount
 * @param count       how many movements share them (at least 2)
 * @param description description of the first one
 */
public record DuplicateGroup(UUID accountId, LocalDate date, Money amount, int count, String description) {

    public DuplicateGroup {
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(description, "description");
    }
}
