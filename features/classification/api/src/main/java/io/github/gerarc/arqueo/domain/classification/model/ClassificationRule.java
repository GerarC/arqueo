package io.github.gerarc.arqueo.domain.classification.model;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * A rule that classifies the movements whose normalised description matches its pattern. The first enabled rule
 * (lowest priority number) that matches a movement decides its classification.
 *
 * @param id          stable identifier
 * @param priority    order of the rule; lower numbers are tried first
 * @param enabled     whether the rule is tried
 * @param builtin     whether the rule was seeded (it stays editable and deletable)
 * @param matchMode   how the pattern is compared
 * @param pattern     the pattern as the user wrote it
 * @param accountKind only movements of accounts of this kind, when present
 * @param institution only movements of accounts of this institution code, when present
 * @param sign        the direction of the money
 * @param type        the transaction type to assign, when present
 * @param categoryId  the category to assign, when present
 * @param minAmount   only movements whose absolute amount is at least this, when present
 * @param maxAmount   only movements whose absolute amount is at most this, when present
 * @param dayOfMonth  only movements booked on this day of the month (1 to 31), when present
 * @param lastDayOfMonth with {@code dayOfMonth}, the last day of a range that starts there, when present
 */
public record ClassificationRule(
        UUID id,
        int priority,
        boolean enabled,
        boolean builtin,
        MatchMode matchMode,
        String pattern,
        Optional<AccountKind> accountKind,
        Optional<String> institution,
        RuleSign sign,
        Optional<TransactionType> type,
        Optional<UUID> categoryId,
        Optional<BigDecimal> minAmount,
        Optional<BigDecimal> maxAmount,
        Optional<Integer> dayOfMonth,
        Optional<Integer> lastDayOfMonth) {

    public ClassificationRule {
        Objects.requireNonNull(id, "id");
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
        if (type.isEmpty() && categoryId.isEmpty()) {
            throw new IllegalArgumentException("a rule assigns a type, a category or both");
        }
    }

    /** A rule whose day condition, if any, is one exact day. */
    public ClassificationRule(UUID id, int priority, boolean enabled, boolean builtin, MatchMode matchMode,
            String pattern, Optional<AccountKind> accountKind, Optional<String> institution, RuleSign sign,
            Optional<TransactionType> type, Optional<UUID> categoryId, Optional<BigDecimal> minAmount,
            Optional<BigDecimal> maxAmount, Optional<Integer> dayOfMonth) {
        this(id, priority, enabled, builtin, matchMode, pattern, accountKind, institution, sign, type, categoryId,
                minAmount, maxAmount, dayOfMonth, Optional.empty());
    }

    /** A rule without amount or day conditions. */
    public ClassificationRule(UUID id, int priority, boolean enabled, boolean builtin, MatchMode matchMode,
            String pattern, Optional<AccountKind> accountKind, Optional<String> institution, RuleSign sign,
            Optional<TransactionType> type, Optional<UUID> categoryId) {
        this(id, priority, enabled, builtin, matchMode, pattern, accountKind, institution, sign, type, categoryId,
                Optional.empty(), Optional.empty(), Optional.empty());
    }

    /** The same rule at another position. */
    public ClassificationRule withPriority(int value) {
        return new ClassificationRule(id, value, enabled, builtin, matchMode, pattern, accountKind, institution,
                sign, type, categoryId, minAmount, maxAmount, dayOfMonth, lastDayOfMonth);
    }
}
