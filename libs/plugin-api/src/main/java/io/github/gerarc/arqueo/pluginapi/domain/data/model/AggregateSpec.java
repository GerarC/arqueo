package io.github.gerarc.arqueo.pluginapi.domain.data.model;

import java.util.Optional;

/** One value computed per group: {@code COUNT} needs no field; {@code SUM} and {@code AVG} need a number. */
public record AggregateSpec(AggregateKind kind, Optional<String> field, String alias) {
}
