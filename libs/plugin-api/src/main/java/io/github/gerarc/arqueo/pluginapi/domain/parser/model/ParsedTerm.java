package io.github.gerarc.arqueo.pluginapi.domain.parser.model;

import java.util.Objects;

/**
 * One date or rate the statement prints (contract 4).
 *
 * @param type   what it is
 * @param detail tells apart two of the same type; empty when there is one
 * @param value  an ISO date for {@link TermType#DUE_DATE}, a plain decimal such as {@code 9.25} for a rate
 * @param at     where it was read
 */
public record ParsedTerm(TermType type, String detail, String value, Position at) {

    public ParsedTerm {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(detail, "detail");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(at, "at");
    }
}
