package io.github.gerarc.arqueo.application.classification.extension;

import io.github.gerarc.arqueo.domain.data.extension.EntityWriter;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.classification.api.CreateClassificationRuleServicePort;
import io.github.gerarc.arqueo.domain.classification.api.DeleteClassificationRuleServicePort;
import io.github.gerarc.arqueo.domain.classification.api.ListClassificationRulesServicePort;
import io.github.gerarc.arqueo.domain.classification.api.UpdateClassificationRuleServicePort;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationRuleDraft;
import io.github.gerarc.arqueo.domain.classification.model.MatchMode;
import io.github.gerarc.arqueo.domain.classification.model.RuleSign;
import io.github.gerarc.arqueo.domain.classification.model.UpdateClassificationRuleCommand;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataConstants.ENTITY_RULE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.BAD_VALUE;

/**
 * Classification rules: created, changed and deleted through the use cases that apply the rules again afterwards. A
 * deletion is undone by creating the rule again (it gets a new id and goes to the end of the order).
 */
public final class RuleWriter implements EntityWriter {

    private static final String MATCH_MODE = "matchMode";
    private static final String PATTERN = "pattern";
    private static final String SIGN = "sign";
    private static final String ENABLED = "enabled";
    private static final String TYPE = "type";
    private static final String CATEGORY = "categoryId";
    private static final String ACCOUNT_KIND = "accountKind";
    private static final String INSTITUTION = "institution";
    private static final String MIN_AMOUNT = "minAmount";
    private static final String MAX_AMOUNT = "maxAmount";
    private static final String DAY_OF_MONTH = "dayOfMonth";
    private static final String LAST_DAY_OF_MONTH = "lastDayOfMonth";

    private final CreateClassificationRuleServicePort create;
    private final UpdateClassificationRuleServicePort update;
    private final DeleteClassificationRuleServicePort delete;
    private final ListClassificationRulesServicePort list;

    public RuleWriter(CreateClassificationRuleServicePort create, UpdateClassificationRuleServicePort update,
            DeleteClassificationRuleServicePort delete, ListClassificationRulesServicePort list) {
        this.create = Objects.requireNonNull(create, "create");
        this.update = Objects.requireNonNull(update, "update");
        this.delete = Objects.requireNonNull(delete, "delete");
        this.list = Objects.requireNonNull(list, "list");
    }

    @Override
    public String entity() {
        return ENTITY_RULE;
    }

    @Override
    public Set<String> editableFields() {
        return Set.of(MATCH_MODE, PATTERN, SIGN, ENABLED, TYPE, CATEGORY, ACCOUNT_KIND, INSTITUTION, MIN_AMOUNT,
                MAX_AMOUNT, DAY_OF_MONTH, LAST_DAY_OF_MONTH);
    }

    @Override
    public boolean exists(String id) {
        return find(id).isPresent();
    }

    @Override
    public Map<String, String> current(String id) {
        Map<String, String> state = new HashMap<>();
        find(id).ifPresent((ClassificationRule rule) -> {
            state.put(MATCH_MODE, rule.matchMode().name());
            state.put(PATTERN, rule.pattern());
            state.put(SIGN, rule.sign().name());
            state.put(ENABLED, Boolean.toString(rule.enabled()));
            rule.type().ifPresent(type -> state.put(TYPE, type.name()));
            rule.categoryId().ifPresent(category -> state.put(CATEGORY, category.toString()));
            rule.accountKind().ifPresent(kind -> state.put(ACCOUNT_KIND, kind.name()));
            rule.institution().ifPresent(institution -> state.put(INSTITUTION, institution));
            rule.minAmount().ifPresent(amount -> state.put(MIN_AMOUNT, amount.toPlainString()));
            rule.maxAmount().ifPresent(amount -> state.put(MAX_AMOUNT, amount.toPlainString()));
            rule.dayOfMonth().ifPresent(day -> state.put(DAY_OF_MONTH, day.toString()));
            rule.lastDayOfMonth().ifPresent(day -> state.put(LAST_DAY_OF_MONTH, day.toString()));
        });
        return state;
    }

    @Override
    public void apply(String id, Map<String, String> values) {
        update.updateClassificationRule(new UpdateClassificationRuleCommand(uuid(id), draft(values)));
    }

    @Override
    public boolean creatable() {
        return true;
    }

    @Override
    public String create(Map<String, String> values) {
        return create.createClassificationRule(draft(values)).id().toString();
    }

    @Override
    public boolean deletable() {
        return true;
    }

    @Override
    public void delete(String id) {
        delete.deleteClassificationRule(uuid(id));
    }

    private Optional<ClassificationRule> find(String id) {
        return list.listClassificationRules().stream().filter(rule -> rule.id().toString().equals(id)).findFirst();
    }

    private static ClassificationRuleDraft draft(Map<String, String> values) {
        try {
            return new ClassificationRuleDraft(
                    MatchMode.valueOf(required(values, MATCH_MODE)),
                    required(values, PATTERN),
                    optional(values, ACCOUNT_KIND, AccountKind::valueOf),
                    optional(values, INSTITUTION, Function.identity()),
                    Optional.ofNullable(values.get(SIGN)).map(RuleSign::valueOf).orElse(RuleSign.ANY),
                    optional(values, TYPE, TransactionType::valueOf),
                    optional(values, CATEGORY, RuleWriter::uuid),
                    Optional.ofNullable(values.get(ENABLED)).map(Boolean::parseBoolean).orElse(true),
                    optional(values, MIN_AMOUNT, BigDecimal::new),
                    optional(values, MAX_AMOUNT, BigDecimal::new),
                    optional(values, DAY_OF_MONTH, Integer::valueOf),
                    optional(values, LAST_DAY_OF_MONTH, Integer::valueOf));
        } catch (IllegalArgumentException _) {
            throw new DataQueryException(BAD_VALUE, ENTITY_RULE);
        }
    }

    private static String required(Map<String, String> values, String field) {
        String value = values.get(field);
        if (value == null) {
            throw new DataQueryException(BAD_VALUE, ENTITY_RULE, field);
        }
        return value;
    }

    private static <T> Optional<T> optional(Map<String, String> values, String field, Function<String, T> parse) {
        return Optional.ofNullable(values.get(field)).map(parse);
    }

    private static UUID uuid(String text) {
        try {
            return UUID.fromString(text);
        } catch (IllegalArgumentException _) {
            throw new DataQueryException(BAD_VALUE, "id");
        }
    }
}
