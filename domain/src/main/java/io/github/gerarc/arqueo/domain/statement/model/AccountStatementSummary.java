package io.github.gerarc.arqueo.domain.statement.model;

import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;

import java.util.Objects;
import java.util.Optional;

/**
 * The figures printed in the summary box of an account statement, exactly as the document prints them.
 *
 * <p>Formats group the same movements differently: for example one prints the financial transaction tax inside
 * its debits total and another prints it on its own line. Each parser maps its document to these components
 * and its reconciliation relates them to the movements.
 *
 * @param totalCredits              total of the money that came in, as the summary prints it
 * @param totalDebits               total of the money that went out (positive), as the summary prints it
 * @param interestPaid              interest or yield paid in the period, when the summary reports it
 * @param withholdingTax            tax withheld at source in the period, when the summary reports it
 * @param financialTransactionTax   financial transaction tax (4x1000, positive) printed on its own line
 * @param withdrawalCosts           withdrawal costs (positive) printed on their own line
 */
public record AccountStatementSummary(
        SourcedMoney totalCredits,
        SourcedMoney totalDebits,
        Optional<SourcedMoney> interestPaid,
        Optional<SourcedMoney> withholdingTax,
        Optional<SourcedMoney> financialTransactionTax,
        Optional<SourcedMoney> withdrawalCosts) {

    public AccountStatementSummary {
        Objects.requireNonNull(totalCredits, "totalCredits");
        Objects.requireNonNull(totalDebits, "totalDebits");
        Objects.requireNonNull(interestPaid, "interestPaid");
        Objects.requireNonNull(withholdingTax, "withholdingTax");
        Objects.requireNonNull(financialTransactionTax, "financialTransactionTax");
        Objects.requireNonNull(withdrawalCosts, "withdrawalCosts");
    }
}
