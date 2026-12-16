package io.github.gerarc.arqueo.application.taxentry.utils;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.taxentry.exception.InvalidTaxEntryException;

import static io.github.gerarc.arqueo.application.taxentry.utils.constants.TaxEntryValidationConstants.MAX_TEXT_LENGTH;

/** The checks every manual entry passes, new or changed: a concept, short texts, an amount that is not negative. */
public final class TaxEntryValidation {

    private TaxEntryValidation() {
    }

    public static void check(String concept, String reference, Money amount) {
        if (concept.isBlank()) {
            throw InvalidTaxEntryException.blankConcept();
        }
        if (concept.strip().length() > MAX_TEXT_LENGTH || reference.strip().length() > MAX_TEXT_LENGTH) {
            throw InvalidTaxEntryException.tooLong(MAX_TEXT_LENGTH);
        }
        if (amount.amount().signum() < 0) {
            throw InvalidTaxEntryException.negativeAmount();
        }
    }
}
