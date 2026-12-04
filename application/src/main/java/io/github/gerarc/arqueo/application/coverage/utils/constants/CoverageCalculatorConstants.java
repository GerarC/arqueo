package io.github.gerarc.arqueo.application.coverage.utils.constants;

import io.github.gerarc.arqueo.application.coverage.utils.CoverageCalculator;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;

import java.util.Comparator;

/** Constants of {@link CoverageCalculator}. */
public final class CoverageCalculatorConstants {

    private CoverageCalculatorConstants() {
    }

    public static final Comparator<StatementOverview> BY_PERIOD_THEN_HASH = Comparator
            .comparing((StatementOverview s) -> s.period().from())
            .thenComparing(s -> s.period().to())
            .thenComparing(StatementOverview::sha256);

    /** Stable order of accounts: institution, kind, last digits, hash. */
    public static final Comparator<Account> BY_ACCOUNT = Comparator
            .comparing((Account a) -> a.institution().code())
            .thenComparing(a -> a.kind().name())
            .thenComparing(Account::last4)
            .thenComparing(Account::numberHash);
}
