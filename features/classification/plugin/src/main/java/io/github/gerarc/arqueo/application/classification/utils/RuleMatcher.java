package io.github.gerarc.arqueo.application.classification.utils;

import io.github.gerarc.arqueo.application.classification.exception.MatchTimeout;
import io.github.gerarc.arqueo.application.classification.model.TimeLimited;
import io.github.gerarc.arqueo.application.classification.utils.constants.ClassificationLimits;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationCandidate;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.model.MatchMode;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Decides whether a rule matches a movement. Pure.
 *
 * <p>CONTAINS and PREFIX rules look at the normalised key of the movement (upper case, no accents, spaces or
 * punctuation), so their pattern is normalised the same way. A REGEX pattern is applied as written, ignoring case,
 * to the description as printed in the statement, so a pattern may contain spaces. A regular expression that runs for too long on one
 * description counts as not matching (the guard against catastrophic backtracking).
 */
public final class RuleMatcher {

    private final ClassificationRule rule;
    private final String normalisedPattern;
    private final Pattern regex;

    public RuleMatcher(ClassificationRule rule) {
        this.rule = rule;
        if (rule.matchMode() == MatchMode.REGEX) {
            this.normalisedPattern = "";
            this.regex = compileOrNull(rule.pattern());
        } else {
            this.normalisedPattern = TextNormalizer.key(rule.pattern());
            this.regex = null;
        }
    }

    public ClassificationRule rule() {
        return rule;
    }

    /** Compiles a user regular expression (ignoring case); throws {@link PatternSyntaxException} when invalid. */
    public static Pattern compileRegex(String pattern) {
        return Pattern.compile(pattern, Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
    }

    /** The first rule, in the given order, that matches the movement. Disabled rules are skipped. */
    public static Optional<ClassificationRule> firstMatch(List<RuleMatcher> ordered,
            ClassificationCandidate candidate) {
        for (RuleMatcher matcher : ordered) {
            if (matcher.rule.enabled() && matcher.matches(candidate)) {
                return Optional.of(matcher.rule);
            }
        }
        return Optional.empty();
    }

    /** Whether the filters, the amount and day conditions and the pattern of the rule accept the movement (the enabled flag is not looked at). */
    public boolean matches(ClassificationCandidate candidate) {
        if (rule.accountKind().isPresent() && rule.accountKind().get() != candidate.accountKind()) {
            return false;
        }
        if (rule.institution().isPresent() && !rule.institution().get().equalsIgnoreCase(candidate.institution())) {
            return false;
        }
        if (!rule.sign().accepts(candidate.amount())) {
            return false;
        }
        if (!matchesAmount(candidate.amount().abs())) {
            return false;
        }
        if (!matchesDay(candidate.date().getDayOfMonth())) {
            return false;
        }
        return matchesDescription(candidate);
    }

    /** The exact day of the rule, or the inclusive range that starts on it. */
    private boolean matchesDay(int day) {
        return rule.dayOfMonth()
                .map(first -> day >= first && day <= rule.lastDayOfMonth().orElse(first))
                .orElse(true);
    }

    /** Both bounds are inclusive and compare the absolute amount. */
    private boolean matchesAmount(java.math.BigDecimal absolute) {
        boolean aboveMin = rule.minAmount().map(min -> absolute.compareTo(min) >= 0).orElse(true);
        boolean belowMax = rule.maxAmount().map(max -> absolute.compareTo(max) <= 0).orElse(true);
        return aboveMin && belowMax;
    }

    private boolean matchesDescription(ClassificationCandidate candidate) {
        String descriptionKey = candidate.descriptionKey();
        return switch (rule.matchMode()) {
            case CONTAINS -> !normalisedPattern.isEmpty() && descriptionKey.contains(normalisedPattern);
            case PREFIX -> !normalisedPattern.isEmpty() && descriptionKey.startsWith(normalisedPattern);
            case REGEX -> regex != null && regexFinds(candidate.description());
        };
    }

    private boolean regexFinds(String description) {
        String text = description.length() > ClassificationLimits.MAX_MATCHED_TEXT_LENGTH
                ? description.substring(0, ClassificationLimits.MAX_MATCHED_TEXT_LENGTH)
                : description;
        try {
            return regex.matcher(new TimeLimited(text, System.nanoTime() + ClassificationLimits.REGEX_BUDGET_NANOS))
                    .find();
        } catch (MatchTimeout _) {
            return false;
        }
    }

    private static Pattern compileOrNull(String pattern) {
        try {
            return compileRegex(pattern);
        } catch (PatternSyntaxException _) {
            return null;
        }
    }
}
