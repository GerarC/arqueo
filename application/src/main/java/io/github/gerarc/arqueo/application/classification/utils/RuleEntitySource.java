package io.github.gerarc.arqueo.application.classification.utils;

import io.github.gerarc.arqueo.application.data.utils.EntitySource;
import io.github.gerarc.arqueo.domain.classification.api.ListClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.ENTITY_RULE;

/** The classification rules in the order they are tried. The pattern may name people, so it is sensitive. */
public final class RuleEntitySource implements EntitySource {

    private static final EntityDescriptor DESCRIPTOR = new EntityDescriptor(ENTITY_RULE, List.of(
            FieldDescriptor.of("id", FieldType.ID),
            FieldDescriptor.of("priority", FieldType.INTEGER),
            FieldDescriptor.of("enabled", FieldType.BOOLEAN),
            FieldDescriptor.of("builtin", FieldType.BOOLEAN),
            FieldDescriptor.of("matchMode", FieldType.ENUM),
            FieldDescriptor.sensitive("pattern", FieldType.TEXT),
            FieldDescriptor.of("type", FieldType.ENUM),
            FieldDescriptor.of("categoryId", FieldType.ID)));

    private final ListClassificationRulesServicePort rules;

    public RuleEntitySource(ListClassificationRulesServicePort rules) {
        this.rules = Objects.requireNonNull(rules, "rules");
    }

    @Override
    public EntityDescriptor descriptor() {
        return DESCRIPTOR;
    }

    @Override
    public List<Map<String, Object>> rows() {
        return rules.listClassificationRules().stream().map(RuleEntitySource::row).toList();
    }

    private static Map<String, Object> row(ClassificationRule rule) {
        Map<String, Object> row = new HashMap<>();
        row.put("id", rule.id().toString());
        row.put("priority", (long) rule.priority());
        row.put("enabled", rule.enabled());
        row.put("builtin", rule.builtin());
        row.put("matchMode", rule.matchMode().name());
        row.put("pattern", rule.pattern());
        rule.type().ifPresent(type -> row.put("type", type.name()));
        rule.categoryId().ifPresent(category -> row.put("categoryId", category.toString()));
        return row;
    }
}
