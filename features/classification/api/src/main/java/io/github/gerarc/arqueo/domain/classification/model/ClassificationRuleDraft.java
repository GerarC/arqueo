package io.github.gerarc.arqueo.domain.classification.model;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * What the user fills in to create or change a rule (everything but its identity, order and built-in flag).
 *
 * @param matchMode   how the pattern is compared
 * @param pattern     the pattern
 * @param accountKind only movements of accounts of this kind, when present
 * @param institution only movements of accounts of this institution code, when present
 * @param sign        the direction of the money
 * @param type        the transaction type to assign, when present
 * @param categoryId  the category to assign, when present
 * @param enabled     whether the rule is tried
 * @param minAmount   only movements whose absolute amount is at least this, when present
 * @param maxAmount   only movements whose absolute amount is at most this, when present
 * @param dayOfMonth  only movements booked on this day of the month (1 to 31), when present
 * @param lastDayOfMonth with {@code dayOfMonth}, the last day of a range that starts there, when present
 */
public record ClassificationRuleDraft(
        MatchMode matchMode,
        String pattern,
        Optional<AccountKind> accountKind,
        Optional<String> institution,
        RuleSign sign,
        Optional<TransactionType> type,
        Optional<UUID> categoryId,
        boolean enabled,
        Optional<BigDecimal> minAmount,
        Optional<BigDecimal> maxAmount,
        Optional<Integer> dayOfMonth,
        Optional<Integer> lastDayOfMonth) {

    public ClassificationRuleDraft {
        Objects.requireNonNull(matchMode, "matchMode");
        Objects.requireNonNull(pattern, "pattern");
        Objects.requireNonNull(accountKind, "accountKind");
        Objects.requireNonNull(institution, "institution");
        Objects.requireNonNull(sign, "sign");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(categoryId, "categoryId");
        Objects.requireNonNull(minAmount, "minAmount");
        Objects.requireNonNull(maxAmount, "maxAmount");
        Objects.requireNonNull(dayOfMonth, "dayOfMonth");
        Objects.requireNonNull(lastDayOfMonth, "lastDayOfMonth");
    }

    /** A draft whose day condition, if any, is one exact day. */
    public ClassificationRuleDraft(MatchMode matchMode, String pattern, Optional<AccountKind> accountKind,
            Optional<String> institution, RuleSign sign, Optional<TransactionType> type,
            Optional<UUID> categoryId, boolean enabled, Optional<BigDecimal> minAmount,
            Optional<BigDecimal> maxAmount, Optional<Integer> dayOfMonth) {
        this(matchMode, pattern, accountKind, institution, sign, type, categoryId, enabled, minAmount, maxAmount,
                dayOfMonth, Optional.empty());
    }

    /** A draft without amount or day conditions. */
    public ClassificationRuleDraft(MatchMode matchMode, String pattern, Optional<AccountKind> accountKind,
            Optional<String> institution, RuleSign sign, Optional<TransactionType> type,
            Optional<UUID> categoryId, boolean enabled) {
        this(matchMode, pattern, accountKind, institution, sign, type, categoryId, enabled, Optional.empty(),
                Optional.empty(), Optional.empty());
    }
}
