package io.github.gerarc.arqueo.pluginapi.domain.parser.model;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

/**
 * What a card statement prints about one of its lines besides the movement (contract 4).
 *
 * @param installment  which instalment of the plan this is
 * @param installments how many the plan has
 * @param pending      what is still owed of the purchase, as a positive amount
 * @param monthlyRate  interest, percent per month
 * @param annualRate   interest, percent effective annual
 */
public record ParsedLineDetail(Optional<Integer> installment, Optional<Integer> installments,
        Optional<BigDecimal> pending, Optional<BigDecimal> monthlyRate, Optional<BigDecimal> annualRate) {

    public ParsedLineDetail {
        Objects.requireNonNull(installment, "installment");
        Objects.requireNonNull(installments, "installments");
        Objects.requireNonNull(pending, "pending");
        Objects.requireNonNull(monthlyRate, "monthlyRate");
        Objects.requireNonNull(annualRate, "annualRate");
    }
}
