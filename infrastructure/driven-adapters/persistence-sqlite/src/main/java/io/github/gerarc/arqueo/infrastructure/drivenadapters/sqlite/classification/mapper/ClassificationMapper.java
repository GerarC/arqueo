package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.mapper;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.CategoryKind;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationCandidate;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationOrigin;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.model.MatchMode;
import io.github.gerarc.arqueo.domain.classification.model.MovementClassification;
import io.github.gerarc.arqueo.domain.classification.model.RuleSign;
import io.github.gerarc.arqueo.domain.classification.model.UnclassifiedMovement;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.row.ClassificationRows.CandidateRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.row.ClassificationRows.CategoryRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.row.ClassificationRows.RuleClassificationRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.row.ClassificationRows.RuleRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.row.ClassificationRows.UnclassifiedRow;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.Optional;
import java.util.UUID;

/** Maps classification rows to the domain. */
public final class ClassificationMapper {

    public Category toCategory(CategoryRow row) {
        return new Category(UUID.fromString(row.id()), Optional.ofNullable(row.key()), Optional.ofNullable(row.name()),
                CategoryKind.valueOf(row.kind()), row.builtin());
    }

    public ClassificationRule toRule(RuleRow row) {
        return new ClassificationRule(UUID.fromString(row.id()), row.priority(), row.enabled(), row.builtin(),
                MatchMode.valueOf(row.matchMode()), row.pattern(),
                Optional.ofNullable(row.accountKind()).map(AccountKind::valueOf),
                Optional.ofNullable(row.institution()), RuleSign.valueOf(row.sign()),
                Optional.ofNullable(row.transactionType()).map(TransactionType::valueOf),
                Optional.ofNullable(row.categoryId()).map(UUID::fromString));
    }

    public ClassificationCandidate toCandidate(CandidateRow row) {
        return new ClassificationCandidate(UUID.fromString(row.movementId()), AccountKind.valueOf(row.accountKind()),
                row.institution(), new BigDecimal(row.amount()), row.descriptionKey());
    }

    public MovementClassification toRuleClassification(RuleClassificationRow row) {
        return new MovementClassification(UUID.fromString(row.movementId()),
                Optional.ofNullable(row.transactionType()).map(TransactionType::valueOf),
                Optional.ofNullable(row.categoryId()).map(UUID::fromString), ClassificationOrigin.RULE,
                Optional.ofNullable(row.ruleId()).map(UUID::fromString));
    }

    public UnclassifiedMovement toUnclassified(UnclassifiedRow row) {
        return new UnclassifiedMovement(UUID.fromString(row.movementId()), UUID.fromString(row.accountId()),
                LocalDate.parse(row.bookingDate()),
                new Money(new BigDecimal(row.amount()), Currency.getInstance(row.currency())),
                row.description() == null ? "" : row.description());
    }
}
