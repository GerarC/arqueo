package io.github.gerarc.arqueo.application.tax.utils;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.tax.exception.InvalidTaxEntryException;

/** The checks every manual entry passes, new or changed: a concept, short texts, an amount that is not negative. */
public final class TaxEntryValidation {

    /** Longest accepted concept or reference, in characters. */
    public static final int MAX_TEXT_LENGTH = 120;

    private TaxEntryValidation() {
    }

    public static void check(String concept, String reference, Money amount) {
        if (concept.strip().isEmpty()) {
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
