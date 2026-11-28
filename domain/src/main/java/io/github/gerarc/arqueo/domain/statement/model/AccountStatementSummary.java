package io.github.gerarc.arqueo.domain.statement.model;

import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import java.util.Objects;
import java.util.Optional;

/**
 * The figures printed in the summary box of an account statement.
 *
 * @param totalCredits   total of the money that came in
 * @param totalDebits    total of the money that went out, as a positive amount
 * @param interestPaid   interest paid in the period, when the summary reports it
 * @param withholdingTax tax withheld at source in the period, when the summary reports it
 */
public record AccountStatementSummary(
        SourcedMoney totalCredits,
        SourcedMoney totalDebits,
        Optional<SourcedMoney> interestPaid,
        Optional<SourcedMoney> withholdingTax) {

    public AccountStatementSummary {
        Objects.requireNonNull(totalCredits, "totalCredits");
        Objects.requireNonNull(totalDebits, "totalDebits");
        Objects.requireNonNull(interestPaid, "interestPaid");
        Objects.requireNonNull(withholdingTax, "withholdingTax");
    }
}
