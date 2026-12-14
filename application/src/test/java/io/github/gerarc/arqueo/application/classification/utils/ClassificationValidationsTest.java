package io.github.gerarc.arqueo.application.classification.utils;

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
        assertThatThrownBy(() -> ClassificationValidations.rule(draft, NO_CATEGORIES))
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
    void aValidDraftKeepsItsConditions() {
        ClassificationRuleDraft valid = ClassificationValidations.rule(draft("100", "100", 31), NO_CATEGORIES);

        assertThat(valid.minAmount()).contains(new BigDecimal("100"));
        assertThat(valid.maxAmount()).contains(new BigDecimal("100"));
        assertThat(valid.dayOfMonth()).contains(31);
    }
}
