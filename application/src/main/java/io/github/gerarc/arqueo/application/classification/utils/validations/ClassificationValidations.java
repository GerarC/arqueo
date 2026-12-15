package io.github.gerarc.arqueo.application.classification.utils.validations;

import io.github.gerarc.arqueo.application.classification.utils.RuleMatcher;
import io.github.gerarc.arqueo.application.classification.utils.constants.ClassificationLimits;
import io.github.gerarc.arqueo.domain.classification.exception.CategoryNotFoundException;
import io.github.gerarc.arqueo.domain.classification.exception.InvalidCategoryException;
import io.github.gerarc.arqueo.domain.classification.exception.InvalidRuleException;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRuleDraft;
import io.github.gerarc.arqueo.domain.classification.model.MatchMode;
import io.github.gerarc.arqueo.domain.classification.spi.CategoryQueryPort;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.PatternSyntaxException;

/** Validations of the rules and categories the user writes. They throw domain exceptions with a code. */
public final class ClassificationValidations {

    private ClassificationValidations() {
    }

    /** Returns the name trimmed, or throws {@link InvalidCategoryException}. */
    public static String categoryName(String name) {
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            throw new InvalidCategoryException("blank");
        }
        if (trimmed.length() > ClassificationLimits.MAX_CATEGORY_NAME_LENGTH) {
            throw new InvalidCategoryException("tooLong");
        }
        if (hasControlCharacters(trimmed)) {
            throw new InvalidCategoryException("controlCharacters");
        }
        return trimmed;
    }

    /**
     * Checks a draft and returns it cleaned (trimmed pattern, lower case institution code, no empty filter).
     * The regular expression is compiled here, so an invalid one is never saved.
     */
    public static ClassificationRuleDraft rule(ClassificationRuleDraft draft, CategoryQueryPort categories) {
        String pattern = draft.pattern().trim();
        if (pattern.isEmpty()) {
            throw new InvalidRuleException("pattern", "blank");
        }
        if (pattern.length() > ClassificationLimits.MAX_PATTERN_LENGTH) {
            throw new InvalidRuleException("pattern", "tooLong");
        }
        if (hasControlCharacters(pattern)) {
            throw new InvalidRuleException("pattern", "controlCharacters");
        }
        if (draft.matchMode() == MatchMode.REGEX) {
            try {
                RuleMatcher.compileRegex(pattern);
            } catch (PatternSyntaxException _) {
                throw new InvalidRuleException("pattern", "invalidRegex");
            }
        } else if (TextNormalizer.key(pattern).isEmpty()) {
            throw new InvalidRuleException("pattern", "noLettersOrDigits");
        }
        Optional<String> institution = draft.institution().map(String::trim).filter(value -> !value.isEmpty())
                .map(value -> value.toLowerCase(Locale.ROOT));
        if (institution.isPresent() && institution.get().length() > ClassificationLimits.MAX_INSTITUTION_LENGTH) {
            throw new InvalidRuleException("institution", "tooLong");
        }
        checkAmounts(draft);
        if (draft.dayOfMonth().isPresent() && (draft.dayOfMonth().get() < ClassificationLimits.MIN_DAY_OF_MONTH
                || draft.dayOfMonth().get() > ClassificationLimits.MAX_DAY_OF_MONTH)) {
            throw new InvalidRuleException("dayOfMonth", "outOfRange");
        }
        if (draft.type().isEmpty() && draft.categoryId().isEmpty()) {
            throw new InvalidRuleException("action", "missing");
        }
        if (draft.categoryId().isPresent() && !categories.exists(draft.categoryId().get())) {
            throw new CategoryNotFoundException(draft.categoryId().get());
        }
        return new ClassificationRuleDraft(draft.matchMode(), pattern, draft.accountKind(), institution,
                draft.sign(), draft.type(), draft.categoryId(), draft.enabled(), draft.minAmount(), draft.maxAmount(),
                draft.dayOfMonth());
    }

    private static void checkAmounts(ClassificationRuleDraft draft) {
        if (draft.minAmount().isPresent() && draft.minAmount().get().signum() < 0) {
            throw new InvalidRuleException("minAmount", "negative");
        }
        if (draft.maxAmount().isPresent() && draft.maxAmount().get().signum() < 0) {
            throw new InvalidRuleException("maxAmount", "negative");
        }
        if (draft.minAmount().isPresent() && draft.maxAmount().isPresent()
                && draft.minAmount().get().compareTo(draft.maxAmount().get()) > 0) {
            throw new InvalidRuleException("maxAmount", "belowMin");
        }
    }

    private static boolean hasControlCharacters(String text) {
        return text.chars().anyMatch(Character::isISOControl);
    }
}
