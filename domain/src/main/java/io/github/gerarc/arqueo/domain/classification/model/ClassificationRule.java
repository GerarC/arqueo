package io.github.gerarc.arqueo.domain.classification.model;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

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
        Optional<UUID> categoryId) {

    public ClassificationRule {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(matchMode, "matchMode");
        Objects.requireNonNull(pattern, "pattern");
        Objects.requireNonNull(accountKind, "accountKind");
        Objects.requireNonNull(institution, "institution");
        Objects.requireNonNull(sign, "sign");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(categoryId, "categoryId");
        if (type.isEmpty() && categoryId.isEmpty()) {
            throw new IllegalArgumentException("a rule assigns a type, a category or both");
        }
    }

    /** The same rule at another position. */
    public ClassificationRule withPriority(int value) {
        return new ClassificationRule(id, value, enabled, builtin, matchMode, pattern, accountKind, institution,
                sign, type, categoryId);
    }
}
