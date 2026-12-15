package io.github.gerarc.arqueo.domain.classification.model;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * A movement the rules may classify: what a rule can look at.
 *
 * @param movementId     the movement
 * @param accountKind    kind of its account
 * @param institution    institution code of its account
 * @param amount         signed amount
 * @param descriptionKey the normalised description key stored with the movement
 * @param description    the description as printed in the statement (spaces kept), for regular expressions
 * @param date           the booking date
 */
public record ClassificationCandidate(UUID movementId, AccountKind accountKind, String institution,
        BigDecimal amount, String descriptionKey, String description, LocalDate date) {

    public ClassificationCandidate {
        Objects.requireNonNull(movementId, "movementId");
        Objects.requireNonNull(accountKind, "accountKind");
        Objects.requireNonNull(institution, "institution");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(descriptionKey, "descriptionKey");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(date, "date");
    }
}
