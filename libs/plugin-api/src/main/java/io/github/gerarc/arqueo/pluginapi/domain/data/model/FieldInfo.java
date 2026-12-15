package io.github.gerarc.arqueo.pluginapi.domain.data.model;

import java.util.Optional;

/**
 * One field of an entity a plugin may read.
 *
 * @param name          the field name
 * @param type          the type of its values: text, whole number ({@code Long}), decimal ({@code BigDecimal}), date
 *                      ({@code LocalDate}) or boolean
 * @param sensitive     whether it needs its own scope ({@code data:<entity>.<field>:read})
 * @param currencyField for an amount, the field that holds its currency; sums of an amount are always split by it
 */
public record FieldInfo(String name, ValueType type, boolean sensitive, Optional<String> currencyField) {
}
