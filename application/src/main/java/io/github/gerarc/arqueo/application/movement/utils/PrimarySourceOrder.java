package io.github.gerarc.arqueo.application.movement.utils;

import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import java.util.Comparator;

/** The order that decides which statement line is the primary source of a movement (ADR 0018). Pure. */
public final class PrimarySourceOrder {

    /** Earliest statement period start first, then file hash, then position in the statement. */
    public static final Comparator<StatementLine> COMPARATOR = Comparator
            .comparing(StatementLine::periodFrom)
            .thenComparing(StatementLine::sha256)
            .thenComparingInt(StatementLine::rowOrdinal);

    private PrimarySourceOrder() {
    }
}
