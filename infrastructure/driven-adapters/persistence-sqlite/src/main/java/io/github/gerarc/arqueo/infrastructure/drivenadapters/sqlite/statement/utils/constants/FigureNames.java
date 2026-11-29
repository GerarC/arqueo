package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.utils.constants;

/** Names of the figures stored in {@code statement_figure}. */
public final class FigureNames {

    public static final String OPENING_BALANCE = "OPENING_BALANCE";
    public static final String CLOSING_BALANCE = "CLOSING_BALANCE";
    public static final String TOTAL_CREDITS = "TOTAL_CREDITS";
    public static final String TOTAL_DEBITS = "TOTAL_DEBITS";
    public static final String INTEREST_PAID = "INTEREST_PAID";
    public static final String WITHHOLDING_TAX = "WITHHOLDING_TAX";
    public static final String FINANCIAL_TRANSACTION_TAX = "FINANCIAL_TRANSACTION_TAX";
    public static final String WITHDRAWAL_COSTS = "WITHDRAWAL_COSTS";

    /** Card statement figures are stored as {@code CARD_<FIGURE>} (ADR 0024). */
    public static final String CARD_PREFIX = "CARD_";

    private FigureNames() {
    }
}
