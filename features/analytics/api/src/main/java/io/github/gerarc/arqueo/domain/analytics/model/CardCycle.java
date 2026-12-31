package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import java.time.LocalDate;
import java.util.Optional;

/**
 * One cut of a card and what was paid for it.
 *
 * @param cut       the cut date
 * @param dueDate   the last day to pay, when printed
 * @param asked     the whole amount of the cut: the printed total payment, else the debt at the cut
 * @param minimum   the minimum payment, when printed
 * @param paid      what was paid towards it up to the next cut
 * @param interest  interest the following statement charges; empty when it says nothing
 * @param outcome   the verdict
 */
public record CardCycle(LocalDate cut, Optional<LocalDate> dueDate, Money asked, Optional<Money> minimum, Money paid,
        Optional<Money> interest, CardPaymentOutcome outcome) {
}
