package io.github.gerarc.arqueo.domain.statement.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import java.math.BigDecimal;
import java.util.Map;

/** The figures of a statement do not add up. */
public class StatementReconciliationException extends DomainException {

    private static final long serialVersionUID = 1L;

    /** Which check failed. */
    public enum Check {
        /** Previous balance plus the movement is not the balance printed on the row. */
        RUNNING_BALANCE,
        /** The last balance is not the closing balance. */
        CLOSING_BALANCE,
        /** The movements that came in do not add up to the printed total. */
        TOTAL_CREDITS,
        /** The movements that went out do not add up to the printed total (as that format groups them). */
        TOTAL_DEBITS,
        /** The financial transaction tax lines do not add up to the printed tax total. */
        FINANCIAL_TRANSACTION_TAX,
        /** The yield or interest movements do not match the printed interest figure. */
        INTEREST,
        /** Opening balance plus the printed components is not the closing balance. */
        BALANCE_EQUATION,
        /** On a card row, the value of the month plus the interest is not the row total. */
        ROW_TOTAL,
        /** On a card row, the value of the month plus the remaining amount is not the purchase value. */
        INSTALLMENTS,
        /** A card payment is not the sum of its parts, or its row total is not the capital paid. */
        PAYMENT_SPLIT,
        /** The row totals do not add up to the printed minimum payment. */
        MINIMUM_PAYMENT,
        /** The remaining amounts do not add up to the printed remaining debt. */
        REMAINING_DEBT,
        /** The fee rows do not add up to the printed fee figure. */
        FEES,
        /** Minimum payment plus remaining debt is not the printed total debt. */
        TOTAL_DEBT,
        /** The credit limit is not the used credit plus the available credit. */
        CREDIT_LINE,
        /** The printed debt or total payment is not the exact debt rounded up to the whole currency unit. */
        PRINTED_DEBT,
        /** The printed minimum payment is greater than the printed total payment. */
        MINIMUM_PAYMENT_LIMIT,
        /** Units before plus the units of the movements is not the units after (within the rounding of each row). */
        UNITS,
        /** The units after times the unit value is not the closing balance. */
        UNIT_VALUE,
        /** The withholding rows do not add up to the printed withholding. */
        WITHHOLDING,
        /** The assets of the summary do not add up to the total assets. */
        ASSETS_TOTAL,
        /** The liabilities of the summary do not add up to the total liabilities. */
        LIABILITIES_TOTAL,
        /** Total assets minus total liabilities is not the total portfolio. */
        PORTFOLIO_TOTAL,
        /** The positions of the detail page do not add up to the figures of the summary. */
        POSITIONS_TOTAL,
        /** A position value is not what its parts imply. */
        POSITION_VALUE,
        /** A fund position of the portfolio does not match the balance of its fund page. */
        FUND_CROSS_CHECK
    }

    private final Check check;

    public StatementReconciliationException(Check check, SourceRef where, Money expected, Money actual) {
        this(check, where, expected.amount(), actual.amount());
    }

    /** For figures that are not money (units), which keep more decimals than a currency allows. */
    public StatementReconciliationException(Check check, SourceRef where, BigDecimal expected, BigDecimal actual) {
        super("statement.reconciliation." + check.name(), Map.of(
                "check", check.name(),
                "page", String.valueOf(where.page()),
                "line", String.valueOf(where.line()),
                "expected", expected.toPlainString(),
                "actual", actual.toPlainString()));
        this.check = check;
    }

    public Check check() {
        return check;
    }
}
