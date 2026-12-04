package io.github.gerarc.arqueo.domain.classification.model;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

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
 */
public record ClassificationRuleDraft(
        MatchMode matchMode,
        String pattern,
        Optional<AccountKind> accountKind,
        Optional<String> institution,
        RuleSign sign,
        Optional<TransactionType> type,
        Optional<UUID> categoryId,
        boolean enabled) {

    public ClassificationRuleDraft {
        Objects.requireNonNull(matchMode, "matchMode");
        Objects.requireNonNull(pattern, "pattern");
        Objects.requireNonNull(accountKind, "accountKind");
        Objects.requireNonNull(institution, "institution");
        Objects.requireNonNull(sign, "sign");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(categoryId, "categoryId");
    }
}
