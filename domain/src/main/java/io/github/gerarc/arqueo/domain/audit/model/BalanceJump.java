package io.github.gerarc.arqueo.domain.audit.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Two consecutive lines of one statement whose printed balances do not follow from the amount: the previous
 * balance plus the amount is not the balance printed after the line.
 *
 * @param accountId   the account
 * @param date        booking date of the line
 * @param description description as the statement prints it
 * @param expected    previous balance plus the amount of the line
 * @param printed     balance the statement prints after the line
 */
public record BalanceJump(UUID accountId, LocalDate date, String description, Money expected, Money printed) {

    public BalanceJump {
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(expected, "expected");
        Objects.requireNonNull(printed, "printed");
    }

    /** Printed minus expected. */
    public Money difference() {
        return printed.minus(expected);
    }
}
