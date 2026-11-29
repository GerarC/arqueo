package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.utils.constants;

/** Values of the {@code statement.kind} column. */
public final class StatementKinds {

    public static final String ACCOUNT_STATEMENT = "ACCOUNT_STATEMENT";

    public static final String CARD_STATEMENT = "CARD_STATEMENT";

    public static final String FUND_STATEMENT = "FUND_STATEMENT";

    public static final String PORTFOLIO_SNAPSHOT = "PORTFOLIO_SNAPSHOT";

    private StatementKinds() {
    }
}
