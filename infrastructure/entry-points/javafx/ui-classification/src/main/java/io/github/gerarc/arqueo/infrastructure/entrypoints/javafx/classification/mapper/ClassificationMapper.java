package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.mapper;

import io.github.gerarc.arqueo.domain.classification.model.*;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.CategoryNames;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.CategoryKind;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.model.MatchMode;
import io.github.gerarc.arqueo.domain.classification.model.RuleSign;
import io.github.gerarc.arqueo.domain.classification.model.UnclassifiedMovement;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel.CategoryVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel.RuleVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel.UnclassifiedVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

/** Turns the classification models into rows with translated texts. */
public final class ClassificationMapper {

    private final Messages messages;
    private final DisplayFormats formats;
    private final EnumLabels labels;
    private final CategoryNames names;
    private final Function<UUID, Optional<String>> accountLabel;

    public ClassificationMapper(Messages messages, DisplayFormats formats, EnumLabels labels, CategoryNames names,
            Function<UUID, Optional<String>> accountLabel) {
        this.messages = messages;
        this.formats = formats;
        this.labels = labels;
        this.names = names;
        this.accountLabel = accountLabel;
    }

    /** The rules in the order they are tried (as the query gives them); the number shown is the place in that order. */
    public List<RuleVm> rules(List<ClassificationRule> rules) {
        List<RuleVm> rows = new java.util.ArrayList<>();
        for (int i = 0; i < rules.size(); i++) {
            rows.add(rule(rules.get(i), i + 1));
        }
        return rows;
    }

    public RuleVm rule(ClassificationRule rule, int position) {
        return new RuleVm(rule.id(), position, rule.pattern(), mode(rule.matchMode()), sign(rule.sign()),
                rule.type().map(labels::transactionType).orElse(messages.get("classification.category.none")),
                names.text(rule.categoryId()), conditions(rule), rule.enabled(), rule);
    }

    /** The amount and day conditions in one short text, empty when the rule has none. */
    private String conditions(ClassificationRule rule) {
        List<String> parts = new java.util.ArrayList<>();
        rule.minAmount().ifPresent(min -> parts.add(messages.get("classification.rule.cond.min", min.toPlainString())));
        rule.maxAmount().ifPresent(max -> parts.add(messages.get("classification.rule.cond.max", max.toPlainString())));
        rule.dayOfMonth().ifPresent(day -> parts.add(rule.lastDayOfMonth()
                .map(last -> messages.get("classification.rule.cond.days", day, last))
                .orElseGet(() -> messages.get("classification.rule.cond.day", day))));
        return String.join(", ", parts);
    }

    public List<CategoryVm> categories(List<Category> categories) {
        return categories.stream().map(this::category).toList();
    }

    private CategoryVm category(Category category) {
        return new CategoryVm(category.id(), names.display(category), kind(category.kind()),
                messages.get(category.builtin() ? "classification.category.builtin"
                        : "classification.category.custom"), category.builtin());
    }

    public List<UnclassifiedVm> unclassified(List<UnclassifiedMovement> movements) {
        return movements.stream().map(this::unclassified)
                .sorted(Comparator.comparing(UnclassifiedVm::date).reversed()).toList();
    }

    private UnclassifiedVm unclassified(UnclassifiedMovement movement) {
        return new UnclassifiedVm(movement.movementId(), movement.date(), formats.date(movement.date()),
                movement.amount().amount(), formats.money(movement.amount()),
                accountLabel.apply(movement.accountId()).orElseGet(() -> messages.get("transfers.account.unknown")),
                movement.description(), movement);
    }

    public String mode(MatchMode mode) {
        return switch (mode) {
            case CONTAINS -> messages.get("classification.mode.contains");
            case PREFIX -> messages.get("classification.mode.prefix");
            case REGEX -> messages.get("classification.mode.regex");
        };
    }

    public String sign(RuleSign sign) {
        return switch (sign) {
            case ANY -> messages.get("classification.sign.any");
            case IN -> messages.get("classification.sign.in");
            case OUT -> messages.get("classification.sign.out");
        };
    }

    public String kind(CategoryKind kind) {
        return switch (kind) {
            case INCOME -> messages.get("classification.kind.income");
            case EXPENSE -> messages.get("classification.kind.expense");
            case NEUTRAL -> messages.get("classification.kind.neutral");
        };
    }
}
