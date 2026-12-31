package io.github.gerarc.arqueo.application.classification.utils;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationCandidate;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.model.MatchMode;
import io.github.gerarc.arqueo.domain.classification.model.RuleSign;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** The text, amount and day-of-month conditions of a rule (synthetic data only). */
class RuleMatcherTest {

    private static ClassificationRule rule(Optional<BigDecimal> min, Optional<BigDecimal> max,
            Optional<Integer> day) {
        return new ClassificationRule(UUID.randomUUID(), 1, true, false, MatchMode.CONTAINS, "RENT",
                Optional.empty(), Optional.empty(), RuleSign.ANY, Optional.of(TransactionType.PURCHASE),
                Optional.empty(), min, max, day);
    }

    @Test
    void aDayRangeAcceptsItsBoundsAndTheDaysBetween() {
        RuleMatcher matcher = new RuleMatcher(new ClassificationRule(UUID.randomUUID(), 1, true, false,
                MatchMode.CONTAINS, "RENT", Optional.empty(), Optional.empty(), RuleSign.ANY, Optional.empty(),
                Optional.of(UUID.randomUUID()), Optional.empty(), Optional.empty(), Optional.of(13), Optional.of(19)));

        assertThat(matcher.matches(movement("-100", "RENT", 12))).isFalse();
        assertThat(matcher.matches(movement("-100", "RENT", 13))).isTrue();
        assertThat(matcher.matches(movement("-100", "RENT", 19))).isTrue();
        assertThat(matcher.matches(movement("-100", "RENT", 20))).isFalse();
    }

    private static ClassificationCandidate movement(String amount, String description, int dayOfMonth) {
        return new ClassificationCandidate(UUID.randomUUID(), AccountKind.SAVINGS, "synthetic-bank",
                new BigDecimal(amount), TextNormalizer.key(description), description, LocalDate.of(2031, 3, dayOfMonth));
    }

    @Test
    void aRuleWithoutAmountOrDayConditionsBehavesAsBefore() {
        RuleMatcher matcher = new RuleMatcher(rule(Optional.empty(), Optional.empty(), Optional.empty()));

        assertThat(matcher.matches(movement("-10.00", "MONTHLY RENT", 4))).isTrue();
        assertThat(matcher.matches(movement("-10.00", "GROCERIES", 4))).isFalse();
    }

    @Test
    void theAmountBoundsAreInclusiveAndCompareTheAbsoluteAmount() {
        RuleMatcher matcher = new RuleMatcher(rule(Optional.of(new BigDecimal("100")),
                Optional.of(new BigDecimal("200")), Optional.empty()));

        assertThat(matcher.matches(movement("-100.00", "RENT", 1))).isTrue();
        assertThat(matcher.matches(movement("200", "RENT", 1))).isTrue();
        assertThat(matcher.matches(movement("-99.99", "RENT", 1))).isFalse();
        assertThat(matcher.matches(movement("-200.01", "RENT", 1))).isFalse();
    }

    @Test
    void aMinimumWithoutMaximumHasNoUpperLimit() {
        RuleMatcher matcher = new RuleMatcher(rule(Optional.of(new BigDecimal("50")), Optional.empty(),
                Optional.empty()));

        assertThat(matcher.matches(movement("-5000000", "RENT", 1))).isTrue();
        assertThat(matcher.matches(movement("-49", "RENT", 1))).isFalse();
    }

    @Test
    void theDayOfMonthMustBeTheBookingDay() {
        RuleMatcher matcher = new RuleMatcher(rule(Optional.empty(), Optional.empty(), Optional.of(5)));

        assertThat(matcher.matches(movement("-10", "RENT", 5))).isTrue();
        assertThat(matcher.matches(movement("-10", "RENT", 6))).isFalse();
    }

    @Test
    void everyConditionMustHoldAtTheSameTime() {
        RuleMatcher matcher = new RuleMatcher(rule(Optional.of(new BigDecimal("100")), Optional.empty(),
                Optional.of(5)));

        assertThat(matcher.matches(movement("-150", "RENT", 5))).isTrue();
        assertThat(matcher.matches(movement("-150", "RENT", 6))).isFalse();
        assertThat(matcher.matches(movement("-50", "RENT", 5))).isFalse();
        assertThat(matcher.matches(movement("-150", "OTHER", 5))).isFalse();
    }

    private static ClassificationRule textRule(MatchMode mode, String pattern, RuleSign sign, boolean enabled) {
        return new ClassificationRule(UUID.randomUUID(), 1, enabled, false, mode, pattern, Optional.empty(),
                Optional.empty(), sign, Optional.of(TransactionType.PURCHASE), Optional.empty());
    }

    @Test
    void textMatchingIgnoresAccentsCaseAndSpacesAndPrefixOnlyLooksAtTheStart() {
        ClassificationCandidate movement = movement("-10", "PAGO CAFETERIA CENTRAL", 3);

        assertThat(new RuleMatcher(textRule(MatchMode.CONTAINS, "cafetería  central", RuleSign.ANY, true))
                .matches(movement)).isTrue();
        assertThat(new RuleMatcher(textRule(MatchMode.PREFIX, "pago", RuleSign.ANY, true)).matches(movement))
                .isTrue();
        assertThat(new RuleMatcher(textRule(MatchMode.PREFIX, "central", RuleSign.ANY, true)).matches(movement))
                .isFalse();
    }

    @Test
    void aRegexMatchesAndAnInvalidOneNeverMatchesInsteadOfFailing() {
        ClassificationCandidate movement = movement("-10", "CUOTA 12 DE 36", 3);

        assertThat(new RuleMatcher(textRule(MatchMode.REGEX, "CUOTA \\d+ DE", RuleSign.ANY, true))
                .matches(movement)).isTrue();
        assertThat(new RuleMatcher(textRule(MatchMode.REGEX, "([unclosed", RuleSign.ANY, true)).matches(movement))
                .isFalse();
    }

    @Test
    void theSignFilterSeparatesMoneyInFromMoneyOut() {
        RuleMatcher incoming = new RuleMatcher(textRule(MatchMode.CONTAINS, "RENT", RuleSign.IN, true));

        assertThat(incoming.matches(movement("50", "RENT", 1))).isTrue();
        assertThat(incoming.matches(movement("-50", "RENT", 1))).isFalse();
    }

    @Test
    void theFirstEnabledMatchingRuleWinsAndDisabledRulesAreSkipped() {
        ClassificationRule disabled = textRule(MatchMode.CONTAINS, "RENT", RuleSign.ANY, false);
        ClassificationRule first = textRule(MatchMode.CONTAINS, "RENT", RuleSign.ANY, true);
        ClassificationRule second = textRule(MatchMode.CONTAINS, "RENT", RuleSign.ANY, true);

        Optional<ClassificationRule> found = RuleMatcher.firstMatch(
                List.of(new RuleMatcher(disabled), new RuleMatcher(first), new RuleMatcher(second)),
                movement("-1", "MONTHLY RENT", 2));

        assertThat(found).containsSame(first);
    }
}
