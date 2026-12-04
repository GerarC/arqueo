package io.github.gerarc.arqueo.domain.statement.exception;

import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.statement.model.Check;

import java.math.BigDecimal;
import java.util.Map;

/** The figures of a statement do not add up. */
public class StatementReconciliationException extends DomainException {

    private static final long serialVersionUID = 1L;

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
