package io.github.gerarc.arqueo.pluginrunner.protocol;

import java.lang.reflect.Constructor;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Turns the plain data of the plugin contract (records, enums, lists, maps, optionals, numbers, dates) into the tree of
 * {@link Json} and back. Decoding is driven by the <em>declared</em> type, never by a class name in the data: only
 * records and enums of the contract can be created, and a sealed type is resolved among its permitted subclasses. A
 * hostile peer can therefore only produce values the contract already allows.
 */
public final class RecordCodec {

    private static final String CONTRACT_PREFIX = "io.github.gerarc.arqueo.pluginapi.";
    private static final String TYPE = "@type";
    private static final String DECIMAL = "@bd";
    private static final String DATE = "@date";

    private RecordCodec() {
    }

    public static Object encode(Object value) {
        switch (value) {
            case null:
                return null;
            case String _, Boolean _:
                return value;
            case Integer _, Long _:
                return new BigDecimal(value.toString());
            case BigDecimal decimal:
                return Map.of(DECIMAL, decimal.toPlainString());
            case LocalDate date:
                return Map.of(DATE, date.toString());
            case Enum<?> constant:
                return constant.name();
            case Optional<?> optional:
                return optional.map(RecordCodec::encode).orElse(null);
            case List<?> list:
                return list.stream().map(RecordCodec::encode).toList();
            case Set<?> set:
                return set.stream().map(RecordCodec::encode).toList();
            case Map<?, ?> map: {
                Map<String, Object> out = new LinkedHashMap<>();
                map.forEach((key, entry) -> out.put(String.valueOf(key), encode(entry)));
                return out;
            }
            default:
                break;
        }
        Class<?> type = value.getClass();
        if (!type.isRecord() || !type.getName().startsWith(CONTRACT_PREFIX)) {
            throw new IllegalArgumentException("Cannot send " + type.getName());
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put(TYPE, type.getSimpleName());
        try {
            for (RecordComponent component : type.getRecordComponents()) {
                out.put(component.getName(), encode(component.getAccessor().invoke(value)));
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException(e);
        }
        return out;
    }

    @SuppressWarnings("unchecked")
    public static <T> T decode(Object tree, Type type) {
        return (T) decodeAs(tree, type);
    }

    private static Object decodeAs(Object tree, Type type) {
        Class<?> raw = rawOf(type);
        if (raw == Optional.class) {
            return Optional.ofNullable(tree == null ? null : decodeAs(tree, argument(type, 0)));
        }
        if (tree == null) {
            if (raw.isPrimitive()) {
                throw new IllegalArgumentException("A value is missing");
            }
            return null;
        }
        if (raw == Object.class) {
            return decodeLoose(tree);
        }
        if (raw == String.class) {
            return (String) tree;
        }
        if (raw == boolean.class || raw == Boolean.class) {
            return (Boolean) tree;
        }
        if (raw == int.class || raw == Integer.class) {
            return ((BigDecimal) tree).intValueExact();
        }
        if (raw == long.class || raw == Long.class) {
            return ((BigDecimal) tree).longValueExact();
        }
        if (raw == BigDecimal.class) {
            return new BigDecimal((String) ((Map<?, ?>) tree).get(DECIMAL));
        }
        if (raw == LocalDate.class) {
            return LocalDate.parse((String) ((Map<?, ?>) tree).get(DATE));
        }
        if (raw.isEnum()) {
            return enumOf(raw, (String) tree);
        }
        if (raw == List.class || raw == Set.class) {
            List<Object> items = new ArrayList<>();
            for (Object item : (List<?>) tree) {
                items.add(decodeAs(item, argument(type, 0)));
            }
            return raw == Set.class ? Set.copyOf(items) : List.copyOf(items);
        }
        if (raw == Map.class) {
            Map<String, Object> out = new LinkedHashMap<>();
            ((Map<?, ?>) tree).forEach((key, entry) -> out.put((String) key, decodeAs(entry, argument(type, 1))));
            return out;
        }
        return decodeRecord(tree, raw);
    }

    /** A value in a position declared as {@code Object}: only the types a data cell can hold. */
    private static Object decodeLoose(Object tree) {
        if (tree instanceof String || tree instanceof Boolean) {
            return tree;
        }
        if (tree instanceof BigDecimal number) {
            return number.scale() <= 0 || number.stripTrailingZeros().scale() <= 0 ? (Object) number.longValue() : number;
        }
        if (tree instanceof Map<?, ?> map && map.containsKey(DECIMAL)) {
            return new BigDecimal((String) map.get(DECIMAL));
        }
        if (tree instanceof Map<?, ?> map && map.containsKey(DATE)) {
            return LocalDate.parse((String) map.get(DATE));
        }
        throw new IllegalArgumentException("Unexpected value in a data cell");
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object enumOf(Class<?> type, String name) {
        return Enum.valueOf((Class<Enum>) type, name);
    }

    private static Object decodeRecord(Object tree, Class<?> declared) {
        if (!(tree instanceof Map<?, ?> map)) {
            throw new IllegalArgumentException("Expected an object for " + declared.getSimpleName());
        }
        Class<?> target = declared;
        if (!declared.isRecord()) {
            Class<?>[] permitted = declared.getPermittedSubclasses();
            if (!declared.isSealed() || permitted == null) {
                throw new IllegalArgumentException("Cannot create " + declared.getName());
            }
            Object name = map.get(TYPE);
            target = null;
            for (Class<?> candidate : permitted) {
                if (candidate.getSimpleName().equals(name)) {
                    target = candidate;
                }
            }
            if (target == null) {
                throw new IllegalArgumentException("Unknown type for " + declared.getSimpleName());
            }
        }
        if (!target.isRecord() || !target.getName().startsWith(CONTRACT_PREFIX)) {
            throw new IllegalArgumentException("Cannot create " + target.getName());
        }
        RecordComponent[] components = target.getRecordComponents();
        Class<?>[] types = new Class<?>[components.length];
        Object[] values = new Object[components.length];
        for (int i = 0; i < components.length; i++) {
            types[i] = components[i].getType();
            values[i] = decodeAs(map.get(components[i].getName()), components[i].getGenericType());
        }
        try {
            Constructor<?> constructor = target.getDeclaredConstructor(types);
            constructor.setAccessible(true);
            return constructor.newInstance(values);
        } catch (InvocationTargetException e) {
            throw new IllegalArgumentException(e.getCause().getMessage(), e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException(e);
        }
    }

    private static Class<?> rawOf(Type type) {
        if (type instanceof Class<?> raw) {
            return raw;
        }
        if (type instanceof ParameterizedType parameterized) {
            return (Class<?>) parameterized.getRawType();
        }
        if (type instanceof GenericArrayType) {
            throw new IllegalArgumentException("Arrays are not part of the contract");
        }
        return Object.class;
    }

    private static Type argument(Type type, int index) {
        return type instanceof ParameterizedType parameterized ? parameterized.getActualTypeArguments()[index]
                : Object.class;
    }
}
