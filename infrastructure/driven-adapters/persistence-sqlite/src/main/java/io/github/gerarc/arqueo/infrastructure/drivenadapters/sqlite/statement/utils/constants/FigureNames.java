package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.utils.constants;

import io.github.gerarc.arqueo.domain.shared.model.Fact;
import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/** Names of the figures stored in {@code statement_figure}. */
public final class FigureNames {

    public static final String OPENING_BALANCE = "OPENING_BALANCE";
    public static final String CLOSING_BALANCE = "CLOSING_BALANCE";
    public static final String TOTAL_CREDITS = "TOTAL_CREDITS";
    public static final String TOTAL_DEBITS = "TOTAL_DEBITS";

    /** Card statement figures are stored as {@code CARD_<FIGURE>}. */
    public static final String CARD_PREFIX = "CARD_";

    /** Fund statement figures are stored as {@code FUND_<NAME>}: the four {@code FundFigure}s and the fund extras. */
    public static final String FUND_PREFIX = "FUND_";
    public static final String FUND_UNIT_VALUE = "FUND_UNIT_VALUE";
    public static final String FUND_OPENING_UNITS = "FUND_OPENING_UNITS";
    public static final String FUND_CLOSING_UNITS = "FUND_CLOSING_UNITS";
    public static final String FUND_NET_RETURN_PERCENT = "FUND_NET_RETURN_PERCENT";
    public static final String FUND_ANNUAL_FEE_PERCENT = "FUND_ANNUAL_FEE_PERCENT";

    /** Portfolio snapshot figures are stored as {@code PORTFOLIO_<FIGURE>}; the total is also the closing balance. */
    public static final String PORTFOLIO_PREFIX = "PORTFOLIO_";

    /** A fact is stored as {@code KIND}, or {@code KIND:detail} (ADR 0032). */
    private static final String DETAIL_SEPARATOR = ":";

    private static final Set<String> KINDS =
            Arrays.stream(FactKind.values()).map(Enum::name).collect(Collectors.toUnmodifiableSet());

    private FigureNames() {
    }

    public static String of(Fact fact) {
        return fact.detail().isEmpty() ? fact.kind().name()
                : fact.kind().name() + DETAIL_SEPARATOR + fact.detail();
    }

    public static boolean isFact(String name) {
        return KINDS.contains(name.split(DETAIL_SEPARATOR, 2)[0]);
    }

    public static Fact toFact(String name, SourcedMoney value) {
        String[] parts = name.split(DETAIL_SEPARATOR, 2);
        return new Fact(FactKind.valueOf(parts[0]), parts.length > 1 ? parts[1] : "", value);
    }
}
