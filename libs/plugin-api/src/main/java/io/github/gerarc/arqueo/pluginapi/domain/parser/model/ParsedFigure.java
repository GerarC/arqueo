package io.github.gerarc.arqueo.pluginapi.domain.parser.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * One figure the statement prints (contract 4).
 *
 * @param kind   what it is
 * @param detail tells apart two figures of the same kind (for example {@code management} and {@code advance} fees);
 *               empty when there is one
 * @param amount the amount, with the sign {@link FigureKind} describes
 * @param at     where it was read
 */
public record ParsedFigure(FigureKind kind, String detail, BigDecimal amount, Position at) {

    public ParsedFigure {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(detail, "detail");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(at, "at");
    }
}
