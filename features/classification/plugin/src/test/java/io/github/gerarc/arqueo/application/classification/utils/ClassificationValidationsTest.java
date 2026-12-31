package io.github.gerarc.arqueo.application.classification.utils;

import io.github.gerarc.arqueo.application.classification.service.impl.DefaultRuleDraftValidator;
import io.github.gerarc.arqueo.application.classification.utils.validations.ClassificationValidations;
import io.github.gerarc.arqueo.domain.classification.exception.InvalidRuleException;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRuleDraft;
import io.github.gerarc.arqueo.domain.classification.model.MatchMode;
import io.github.gerarc.arqueo.domain.classification.model.RuleSign;
import io.github.gerarc.arqueo.domain.classification.spi.CategoryQueryPort;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Validation of the amount and day conditions of a rule draft. */
class ClassificationValidationsTest {

    private static final CategoryQueryPort NO_CATEGORIES = new CategoryQueryPort() {
        @Override
        public List<Category> findAll() {
            return List.of();
        }

        @Override
        public boolean exists(UUID categoryId) {
            return false;
        }

        @Override
        public boolean anyBuiltinEverStored() {
            return false;
        }
    };

    private static ClassificationRuleDraft draft(String min, String max, Integer day) {
        return new ClassificationRuleDraft(MatchMode.CONTAINS, "RENT", Optional.empty(), Optional.empty(),
                RuleSign.ANY, Optional.of(TransactionType.PURCHASE), Optional.empty(), true,
                Optional.ofNullable(min).map(BigDecimal::new), Optional.ofNullable(max).map(BigDecimal::new),
                Optional.ofNullable(day));
    }

    private static void assertRejected(ClassificationRuleDraft draft, String field, String reason) {
        assertThatThrownBy(() -> new DefaultRuleDraftValidator(NO_CATEGORIES).validate(draft))
                .isInstanceOf(InvalidRuleException.class)
                .hasMessageContaining(field).hasMessageContaining(reason);
    }

    @Test
    void aMinimumAboveTheMaximumIsRejected() {
        assertRejected(draft("200", "100", null), "maxAmount", "belowMin");
    }

    @Test
    void negativeAmountsAreRejected() {
        assertRejected(draft("-1", null, null), "minAmount", "negative");
        assertRejected(draft(null, "-1", null), "maxAmount", "negative");
    }

    @Test
    void aDayOutsideOneToThirtyOneIsRejected() {
        assertRejected(draft(null, null, 0), "dayOfMonth", "outOfRange");
        assertRejected(draft(null, null, 32), "dayOfMonth", "outOfRange");
    }

    @Test
    void aDayRangeNeedsAFirstDayAndCannotEndBeforeIt() {
        assertRejected(rangeDraft(null, 10), "lastDayOfMonth", "needsFirst");
        assertRejected(rangeDraft(10, 9), "lastDayOfMonth", "belowFirst");
        assertRejected(rangeDraft(10, 32), "dayOfMonth", "outOfRange");
        assertThat(new DefaultRuleDraftValidator(NO_CATEGORIES).validate(rangeDraft(10, 12)).lastDayOfMonth())
                .contains(12);
    }

    private static ClassificationRuleDraft rangeDraft(Integer first, Integer last) {
        return new ClassificationRuleDraft(MatchMode.CONTAINS, "RENT", Optional.empty(), Optional.empty(),
                RuleSign.ANY, Optional.of(TransactionType.PURCHASE), Optional.empty(), true, Optional.empty(),
                Optional.empty(), Optional.ofNullable(first), Optional.ofNullable(last));
    }

    @Test
    void aValidDraftKeepsItsConditions() {
        ClassificationRuleDraft valid = new DefaultRuleDraftValidator(NO_CATEGORIES).validate(draft("100", "100", 31));

        assertThat(valid.minAmount()).contains(new BigDecimal("100"));
        assertThat(valid.maxAmount()).contains(new BigDecimal("100"));
        assertThat(valid.dayOfMonth()).contains(31);
    }

    private static ClassificationRuleDraft textDraft(MatchMode mode, String pattern, boolean withAction) {
        return new ClassificationRuleDraft(mode, pattern, Optional.empty(), Optional.empty(), RuleSign.ANY,
                withAction ? Optional.of(TransactionType.PURCHASE) : Optional.empty(), Optional.empty(), true);
    }

    @Test
    void aBlankPatternAnInvalidRegexAndAPatternWithoutLettersAreRejected() {
        assertRejected(textDraft(MatchMode.CONTAINS, "   ", true), "pattern", "blank");
        assertRejected(textDraft(MatchMode.REGEX, "([unclosed", true), "pattern", "invalidRegex");
        assertRejected(textDraft(MatchMode.CONTAINS, "---", true), "pattern", "noLettersOrDigits");
    }

    @Test
    void aRuleThatAssignsNothingIsRejected() {
        assertRejected(textDraft(MatchMode.CONTAINS, "RENT", false), "action", "missing");
    }

    @Test
    void aRuleWithAnUnknownCategoryIsRejected() {
        ClassificationRuleDraft draft = new ClassificationRuleDraft(MatchMode.CONTAINS, "RENT", Optional.empty(),
                Optional.empty(), RuleSign.ANY, Optional.empty(), Optional.of(UUID.randomUUID()), true);

        assertThatThrownBy(() -> new DefaultRuleDraftValidator(NO_CATEGORIES).validate(draft))
                .isInstanceOf(io.github.gerarc.arqueo.domain.classification.exception.CategoryNotFoundException.class);
    }

    @Test
    void theCleanedDraftTrimsThePatternAndLowerCasesTheInstitution() {
        ClassificationRuleDraft draft = new ClassificationRuleDraft(MatchMode.CONTAINS, "  RENT ", Optional.empty(),
                Optional.of(" Example-Bank "), RuleSign.ANY, Optional.of(TransactionType.PURCHASE), Optional.empty(),
                true);

        ClassificationRuleDraft valid = new DefaultRuleDraftValidator(NO_CATEGORIES).validate(draft);

        assertThat(valid.pattern()).isEqualTo("RENT");
        assertThat(valid.institution()).contains("example-bank");
    }
}
