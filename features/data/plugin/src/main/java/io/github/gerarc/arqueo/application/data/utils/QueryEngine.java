package io.github.gerarc.arqueo.application.data.utils;

import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.Aggregate;
import io.github.gerarc.arqueo.domain.data.model.AggregateFunction;
import io.github.gerarc.arqueo.domain.data.model.CompareOperator;
import io.github.gerarc.arqueo.domain.data.model.DataFilter;
import io.github.gerarc.arqueo.domain.data.model.DateBucket;
import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;
import io.github.gerarc.arqueo.domain.data.model.EntityQuery;
import io.github.gerarc.arqueo.domain.data.model.EntityRows;
import io.github.gerarc.arqueo.domain.data.model.FieldDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldType;
import io.github.gerarc.arqueo.domain.data.model.FilterAll;
import io.github.gerarc.arqueo.domain.data.model.FilterAny;
import io.github.gerarc.arqueo.domain.data.model.FilterCompare;
import io.github.gerarc.arqueo.domain.data.model.FilterNot;
import io.github.gerarc.arqueo.domain.data.model.GroupKey;
import io.github.gerarc.arqueo.domain.data.model.SortKey;

import java.math.BigDecimal;
import java.math.MathContext;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataConstants.MAX_ROWS;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.BAD_AGGREGATE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.BAD_VALUE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.UNKNOWN_FIELD;

/**
 * Runs a query over the rows of one entity, in memory: filter, group, aggregate, sort, page. Amounts are decimals and
 * are never added across currencies (an aggregate of an amount is split by its currency field).
 */
public final class QueryEngine {

    private QueryEngine() {
    }

    public static EntityRows run(EntityDescriptor entity, List<Map<String, Object>> rows, EntityQuery query) {
        return run(entity, rows, query, QueryDeadline.none());
    }

    /** As {@link #run(EntityDescriptor, List, EntityQuery)}, stopping with {@code data.timeout} when the deadline passes. */
    public static EntityRows run(EntityDescriptor entity, List<Map<String, Object>> rows, EntityQuery query,
            QueryDeadline deadline) {
        checkFields(entity, query);
        deadline.check();
        List<Map<String, Object>> kept = rows.stream().filter(row -> {
            deadline.tick();
            return query.filter().map(f -> matches(entity, row, f)).orElse(true);
        }).toList();
        boolean grouped = !query.groupBy().isEmpty() || !query.aggregates().isEmpty();
        List<Map<String, Object>> result;
        if (grouped) {
            result = sorted(group(entity, kept, query, deadline), query.sort());
        } else {
            result = sorted(kept, query.sort()).stream().map(row -> project(entity, row, query.fields())).toList();
        }
        deadline.check();
        int limit = query.limit() == 0 ? MAX_ROWS : Math.min(query.limit(), MAX_ROWS);
        int from = Math.min(query.offset(), result.size());
        int to = (int) Math.min((long) from + limit, result.size());
        return new EntityRows(result.subList(from, to), to < result.size());
    }

    private static void checkFields(EntityDescriptor entity, EntityQuery query) {
        List<String> aliases = query.aggregates().stream().map(Aggregate::alias).toList();
        for (String name : query.referencedFields()) {
            if (entity.field(name).isEmpty() && !aliases.contains(name)) {
                throw new DataQueryException(UNKNOWN_FIELD, entity.name(), name);
            }
        }
        for (Aggregate aggregate : query.aggregates()) {
            Optional<FieldDescriptor> field = aggregate.field().flatMap(entity::field);
            boolean needsNumber = aggregate.function() == AggregateFunction.SUM
                    || aggregate.function() == AggregateFunction.AVG;
            if (aggregate.function() != AggregateFunction.COUNT && field.isEmpty()
                    || needsNumber && field.map(f -> f.type() != FieldType.DECIMAL && f.type() != FieldType.INTEGER).orElse(false)) {
                throw new DataQueryException(BAD_AGGREGATE, aggregate.alias());
            }
        }
        for (GroupKey key : query.groupBy()) {
            if (key.bucket() != DateBucket.NONE && entity.field(key.field()).map(f -> f.type() != FieldType.DATE).orElse(true)) {
                throw new DataQueryException(BAD_AGGREGATE, key.field());
            }
        }
    }

    private static boolean matches(EntityDescriptor entity, Map<String, Object> row, DataFilter filter) {
        return switch (filter) {
            case FilterAll all -> all.filters().stream().allMatch(inner -> matches(entity, row, inner));
            case FilterAny any -> any.filters().stream().anyMatch(inner -> matches(entity, row, inner));
            case FilterNot not -> !matches(entity, row, not.filter());
            case FilterCompare compare -> compare(entity.field(compare.field()).orElseThrow(), row.get(compare.field()), compare);
        };
    }

    private static boolean compare(FieldDescriptor field, Object actual, FilterCompare compare) {
        CompareOperator operator = compare.operator();
        if (operator == CompareOperator.IS_NULL) {
            return actual == null;
        }
        if (actual == null) {
            return operator == CompareOperator.NE;
        }
        Object left = coerce(field, actual);
        return switch (operator) {
            case EQ -> sameValue(left, coerce(field, compare.value()));
            case NE -> !sameValue(left, coerce(field, compare.value()));
            case LT -> order(left, coerce(field, compare.value())) < 0;
            case LE -> order(left, coerce(field, compare.value())) <= 0;
            case GT -> order(left, coerce(field, compare.value())) > 0;
            case GE -> order(left, coerce(field, compare.value())) >= 0;
            case IN -> in(field, left, compare.value());
            case CONTAINS -> left.toString().contains(coerce(field, compare.value()).toString());
            case IS_NULL -> false;
        };
    }

    private static boolean in(FieldDescriptor field, Object left, Object values) {
        if (!(values instanceof Collection<?> collection)) {
            throw new DataQueryException(BAD_VALUE, field.name());
        }
        return collection.stream().anyMatch(value -> sameValue(left, coerce(field, value)));
    }

    private static boolean sameValue(Object left, Object right) {
        return left instanceof BigDecimal a && right instanceof BigDecimal b ? a.compareTo(b) == 0 : left.equals(right);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static int order(Object left, Object right) {
        return ((Comparable) left).compareTo(right);
    }

    /** The value in the type of its field (text is lower-cased, so text comparisons ignore case). */
    private static Object coerce(FieldDescriptor field, Object value) {
        if (value == null) {
            throw new DataQueryException(BAD_VALUE, field.name());
        }
        try {
            return switch (field.type()) {
                case DECIMAL -> value instanceof BigDecimal decimal ? decimal : new BigDecimal(value.toString());
                case INTEGER -> value instanceof Number number ? number.longValue() : Long.parseLong(value.toString());
                case DATE -> value instanceof LocalDate date ? date : LocalDate.parse(value.toString());
                case BOOLEAN -> value instanceof Boolean flag ? flag : parseBoolean(value.toString());
                case TEXT -> value.toString().toLowerCase(Locale.ROOT);
                case ENUM, ID -> value.toString();
            };
        } catch (NumberFormatException | DateTimeParseException e) {
            throw new DataQueryException(BAD_VALUE, field.name());
        }
    }

    private static Boolean parseBoolean(String text) {
        if (!"true".equalsIgnoreCase(text) && !"false".equalsIgnoreCase(text)) {
            throw new NumberFormatException(text);
        }
        return Boolean.parseBoolean(text);
    }

    private static Map<String, Object> project(EntityDescriptor entity, Map<String, Object> row, List<String> fields) {
        Map<String, Object> projected = new LinkedHashMap<>();
        Stream<String> names = fields.isEmpty() ? entity.fields().stream().map(FieldDescriptor::name) : fields.stream();
        names.forEach(name -> {
            if (row.get(name) != null) {
                projected.put(name, row.get(name));
            }
        });
        return projected;
    }

    private static List<Map<String, Object>> group(EntityDescriptor entity, List<Map<String, Object>> rows,
            EntityQuery query, QueryDeadline deadline) {
        List<GroupKey> keys = new ArrayList<>(query.groupBy());
        for (Aggregate aggregate : query.aggregates()) {
            aggregate.field().flatMap(entity::field).flatMap(FieldDescriptor::currencyField).ifPresent(currency -> {
                if (keys.stream().noneMatch(key -> key.field().equals(currency))) {
                    keys.add(GroupKey.of(currency));
                }
            });
        }
        Map<List<Object>, List<Map<String, Object>>> groups = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            deadline.tick();
            List<Object> id = new ArrayList<>();
            for (GroupKey key : keys) {
                id.add(bucket(row.get(key.field()), key.bucket()));
            }
            groups.computeIfAbsent(id, ignored -> new ArrayList<>()).add(row);
        }
        List<Map<String, Object>> result = new ArrayList<>();
        groups.forEach((id, members) -> {
            Map<String, Object> out = new LinkedHashMap<>();
            for (int i = 0; i < keys.size(); i++) {
                if (id.get(i) != null) {
                    out.put(keys.get(i).field(), id.get(i));
                }
            }
            for (Aggregate aggregate : query.aggregates()) {
                Object value = aggregate(entity, aggregate, members);
                if (value != null) {
                    out.put(aggregate.alias(), value);
                }
            }
            result.add(out);
        });
        return result;
    }

    private static Object bucket(Object value, DateBucket bucket) {
        if (!(value instanceof LocalDate date) || bucket == DateBucket.NONE) {
            return value;
        }
        return switch (bucket) {
            case DAY -> date;
            case MONTH -> date.withDayOfMonth(1);
            case YEAR -> date.withDayOfYear(1);
            case NONE -> date;
        };
    }

    private static Object aggregate(EntityDescriptor entity, Aggregate aggregate, List<Map<String, Object>> rows) {
        Optional<String> field = aggregate.field();
        List<Object> values = field.map(name -> rows.stream().map(row -> row.get(name)).filter(java.util.Objects::nonNull).toList())
                .orElse(List.of());
        return switch (aggregate.function()) {
            case COUNT -> field.isPresent() ? (long) values.size() : (long) rows.size();
            case MIN -> values.stream().min(QueryEngine::order).orElse(null);
            case MAX -> values.stream().max(QueryEngine::order).orElse(null);
            case SUM -> values.isEmpty() ? null : sum(entity.field(field.get()).orElseThrow(), values);
            case AVG -> values.isEmpty() ? null
                    : toDecimal(sum(entity.field(field.get()).orElseThrow(), values)).divide(BigDecimal.valueOf(values.size()), MathContext.DECIMAL64);
        };
    }

    private static Object sum(FieldDescriptor field, List<Object> values) {
        if (field.type() == FieldType.INTEGER) {
            return values.stream().mapToLong(value -> ((Number) value).longValue()).sum();
        }
        return values.stream().map(QueryEngine::toDecimal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static BigDecimal toDecimal(Object value) {
        return value instanceof BigDecimal decimal ? decimal : BigDecimal.valueOf(((Number) value).longValue());
    }

    /** Sorts by fields of the rows or, for a grouped result, by group keys and aggregate aliases; absent values last. */
    private static List<Map<String, Object>> sorted(List<Map<String, Object>> rows, List<SortKey> sort) {
        if (sort.isEmpty()) {
            return rows;
        }
        Comparator<Map<String, Object>> comparator = null;
        for (SortKey key : sort) {
            Comparator<Map<String, Object>> next = byField(key.field(), key.descending());
            comparator = comparator == null ? next : comparator.thenComparing(next);
        }
        return rows.stream().sorted(comparator).toList();
    }

    private static Comparator<Map<String, Object>> byField(String field, boolean descending) {
        return (a, b) -> {
            Object left = a.get(field);
            Object right = b.get(field);
            if (left == null || right == null) {
                return left == right ? 0 : left == null ? 1 : -1;
            }
            return descending ? order(right, left) : order(left, right);
        };
    }
}
