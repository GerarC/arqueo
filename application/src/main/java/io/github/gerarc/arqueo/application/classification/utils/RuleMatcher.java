package io.github.gerarc.arqueo.application.classification.utils;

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
 * <p>The description of a movement is its normalised key (upper case, no accents, spaces or punctuation), the same
 * one stored with the movement, so the pattern of a CONTAINS or PREFIX rule is normalised the same way. A REGEX
 * pattern is applied as written, ignoring case, to that key. A regular expression that runs for too long on one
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

    /** Whether the filters and the pattern of the rule accept the movement (the enabled flag is not looked at). */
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
        return matchesDescription(candidate.descriptionKey());
    }

    private boolean matchesDescription(String descriptionKey) {
        return switch (rule.matchMode()) {
            case CONTAINS -> !normalisedPattern.isEmpty() && descriptionKey.contains(normalisedPattern);
            case PREFIX -> !normalisedPattern.isEmpty() && descriptionKey.startsWith(normalisedPattern);
            case REGEX -> regex != null && regexFinds(descriptionKey);
        };
    }

    private boolean regexFinds(String descriptionKey) {
        String text = descriptionKey.length() > ClassificationLimits.MAX_MATCHED_TEXT_LENGTH
                ? descriptionKey.substring(0, ClassificationLimits.MAX_MATCHED_TEXT_LENGTH)
                : descriptionKey;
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

    private static final class MatchTimeout extends RuntimeException {
        private static final long serialVersionUID = 1L;

        MatchTimeout() {
            super("regular expression ran too long", null, false, false);
        }
    }

    /** A text that stops the regular expression engine when its time budget is spent. */
    private record TimeLimited(String text, long deadline) implements CharSequence {

        @Override
        public int length() {
            return text.length();
        }

        @Override
        public char charAt(int index) {
            if (System.nanoTime() > deadline) {
                throw new MatchTimeout();
            }
            return text.charAt(index);
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return new TimeLimited(text.substring(start, end), deadline);
        }

        @Override
        public String toString() {
            return text;
        }
    }
}
