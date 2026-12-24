package io.github.gerarc.arqueo.domain.shared.model;

import java.util.Objects;

/**
 * One entry of a parser's dictionary.
 *
 * @param detail tells apart figures of the same kind (a management fee and an advance fee); empty when there is one
 */
public record FactMapping(FactKind kind, FactSign sign, String detail) {

    public FactMapping {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(sign, "sign");
        Objects.requireNonNull(detail, "detail");
    }
}
