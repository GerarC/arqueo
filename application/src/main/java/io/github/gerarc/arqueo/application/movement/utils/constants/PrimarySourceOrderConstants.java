package io.github.gerarc.arqueo.application.movement.utils.constants;

import io.github.gerarc.arqueo.domain.movement.model.StatementLine;

import java.util.Comparator;

public final class PrimarySourceOrderConstants {

    private PrimarySourceOrderConstants() {
    }

    /** Earliest statement period start first, then file hash, then position in the statement. */
    public static final Comparator<StatementLine> COMPARATOR = Comparator
            .comparing(StatementLine::periodFrom)
            .thenComparing(StatementLine::sha256)
            .thenComparingInt(StatementLine::rowOrdinal);
}
