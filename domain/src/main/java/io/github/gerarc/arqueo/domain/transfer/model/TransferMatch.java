package io.github.gerarc.arqueo.domain.transfer.model;

import java.util.Objects;
import java.util.UUID;

/**
 * Two movements of different own accounts that are the two sides of one internal transfer.
 *
 * @param id                id of the match
 * @param outflowMovementId the movement that left the account
 * @param inflowMovementId  the movement that entered the other account
 * @param ruleCode          the rule that created the match
 * @param status            active or removed by the user
 */
public record TransferMatch(
        UUID id,
        UUID outflowMovementId,
        UUID inflowMovementId,
        String ruleCode,
        TransferMatchStatus status) {

    /** Same absolute amount, same booking date, same currency, opposite signs, different accounts. */
    public static final String RULE_SAME_DAY_SAME_AMOUNT = "SAME_DAY_SAME_AMOUNT";

    public TransferMatch {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(outflowMovementId, "outflowMovementId");
        Objects.requireNonNull(inflowMovementId, "inflowMovementId");
        Objects.requireNonNull(ruleCode, "ruleCode");
        Objects.requireNonNull(status, "status");
    }
}
