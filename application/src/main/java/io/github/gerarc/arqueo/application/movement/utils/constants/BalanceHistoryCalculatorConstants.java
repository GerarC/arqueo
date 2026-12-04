package io.github.gerarc.arqueo.application.movement.utils.constants;

import io.github.gerarc.arqueo.application.movement.utils.BalanceHistoryCalculator;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;

import java.util.Comparator;

/** Constants of {@link BalanceHistoryCalculator}. */
public final class BalanceHistoryCalculatorConstants {

    private BalanceHistoryCalculatorConstants() {
    }

    public static final Comparator<StatementOverview> STATEMENT_ORDER = Comparator
            .comparing((StatementOverview s) -> s.period().from())
            .thenComparing(StatementOverview::sha256);
}
