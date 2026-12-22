package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model;

import java.math.BigDecimal;
import java.util.Optional;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;

import java.time.LocalDate;

/**
 * One row of the table, amounts with the signs the document prints.
 *
 * @param valor      the value column (purchase value, fee value or total paid)
 * @param valorMes   the value-of-the-month column (zero on payments)
 * @param interest   the interest value of the month (zero when none)
 * @param total      the total column ({@code -capital} on payments)
 * @param remaining  the remaining column
 * @param capital    on payments, the part paid to capital (zero otherwise)
 * @param interestPaid on payments, the part paid to interest (zero otherwise)
 * @param feesPaid   on payments, the part paid to fees and commissions (zero otherwise)
 * @param source     the anchor line of the row
 */
public record NuCardRowsRow(Kind kind, LocalDate date, String description, Money valor, Money valorMes, Money interest,
        Money total, Money remaining, Money capital, Money interestPaid, Money feesPaid, SourceRef source,
        Optional<BigDecimal> rate) {
}
