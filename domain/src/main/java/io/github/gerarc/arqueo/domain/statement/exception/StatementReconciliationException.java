package io.github.gerarc.arqueo.domain.statement.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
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
        BALANCE_EQUATION
    }

    private final Check check;

    public StatementReconciliationException(Check check, SourceRef where, Money expected, Money actual) {
        super("statement.reconciliation." + check.name(), Map.of(
                "check", check.name(),
                "page", String.valueOf(where.page()),
                "line", String.valueOf(where.line()),
                "expected", expected.amount().toPlainString(),
                "actual", actual.amount().toPlainString()));
        this.check = check;
    }

    public Check check() {
        return check;
    }
}
