package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.utils.constants;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.mapper.StatementMapper;

import java.util.Set;

/** Constants of {@link StatementMapper}. */
public final class StatementMapperConstants {

    private StatementMapperConstants() {
    }

    /** ISO 4217 code for "no currency", the currency column of figures that are numbers and not money. */
    public static final String NO_CURRENCY = "XXX";

    /** The fund figures that are numbers, not money. */
    public static final Set<String> FUND_DECIMALS = Set.of(FigureNames.FUND_UNIT_VALUE,
            FigureNames.FUND_OPENING_UNITS, FigureNames.FUND_CLOSING_UNITS, FigureNames.FUND_NET_RETURN_PERCENT,
            FigureNames.FUND_ANNUAL_FEE_PERCENT);
}
