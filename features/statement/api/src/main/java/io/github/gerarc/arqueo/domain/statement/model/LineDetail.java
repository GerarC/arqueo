package io.github.gerarc.arqueo.domain.statement.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

/**
 * What a statement prints about one of its lines besides the movement, true at the date of that statement (ADR 0032).
 *
 * @param installment  which instalment of the plan this is
 * @param installments how many the plan has
 * @param pending      what is still owed of the purchase
 * @param monthlyRate  interest rate, percent per month
 * @param annualRate   interest rate, percent effective annual
 */
public record LineDetail(
        Optional<Integer> installment,
        Optional<Integer> installments,
        Optional<Money> pending,
        Optional<BigDecimal> monthlyRate,
        Optional<BigDecimal> annualRate) {

    public LineDetail {
        Objects.requireNonNull(installment, "installment");
        Objects.requireNonNull(installments, "installments");
        Objects.requireNonNull(pending, "pending");
        monthlyRate = monthlyRate.map(BigDecimal::stripTrailingZeros);
        annualRate = annualRate.map(BigDecimal::stripTrailingZeros);
    }

    public boolean isEmpty() {
        return installment.isEmpty() && installments.isEmpty() && pending.isEmpty() && monthlyRate.isEmpty()
                && annualRate.isEmpty();
    }
}
