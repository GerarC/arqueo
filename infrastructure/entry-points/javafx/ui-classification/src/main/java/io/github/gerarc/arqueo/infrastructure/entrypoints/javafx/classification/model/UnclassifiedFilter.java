package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.model;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.classification.model.MatchMode;
import io.github.gerarc.arqueo.domain.classification.model.RuleSign;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/**
 * What the unclassified tab keeps of its list. Text, sign, amounts, day, account kind and institution are what a rule
 * can express; the account, the dates and "repeated only" are not, so a rule made from the filters leaves them out.
 *
 * @param text         the text to look for in the description; blank looks at nothing
 * @param mode         how the text is compared (the same modes as a rule)
 * @param sign         the direction of the money
 * @param min          the smallest absolute amount
 * @param max          the largest absolute amount
 * @param account      one account
 * @param kind         the kind of account
 * @param institution  the institution code
 * @param from         the first date
 * @param to           the last date
 * @param day          the day of the month
 * @param repeatedOnly only descriptions that appear more than once in the list
 * @param lastDay      with {@code day}, the last day of a range that starts there
 */
public record UnclassifiedFilter(String text, MatchMode mode, RuleSign sign, Optional<BigDecimal> min,
        Optional<BigDecimal> max, Optional<UUID> account, Optional<AccountKind> kind, Optional<String> institution,
        Optional<LocalDate> from, Optional<LocalDate> to, Optional<Integer> day, boolean repeatedOnly,
        Optional<Integer> lastDay) {

    /** The filter that lets everything through. */
    public static UnclassifiedFilter none() {
        return new UnclassifiedFilter("", MatchMode.CONTAINS, RuleSign.ANY, Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
                Optional.empty(), false, Optional.empty());
    }

    /** A filter whose day, if any, is one exact day. */
    public UnclassifiedFilter(String text, MatchMode mode, RuleSign sign, Optional<BigDecimal> min,
            Optional<BigDecimal> max, Optional<UUID> account, Optional<AccountKind> kind, Optional<String> institution,
            Optional<LocalDate> from, Optional<LocalDate> to, Optional<Integer> day, boolean repeatedOnly) {
        this(text, mode, sign, min, max, account, kind, institution, from, to, day, repeatedOnly, Optional.empty());
    }

    /** Whether it lets everything through. */
    public boolean isNone() {
        return equals(none());
    }

    /** Whether a rule can express everything this filter asks for. */
    public boolean ruleCanExpress() {
        return account.isEmpty() && from.isEmpty() && to.isEmpty() && !repeatedOnly;
    }
}
