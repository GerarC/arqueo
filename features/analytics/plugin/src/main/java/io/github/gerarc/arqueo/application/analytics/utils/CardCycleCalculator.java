package io.github.gerarc.arqueo.application.analytics.utils;

import io.github.gerarc.arqueo.domain.analytics.model.CardCycle;
import io.github.gerarc.arqueo.domain.analytics.model.CardPaymentOutcome;
import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.CardStatement;
import io.github.gerarc.arqueo.domain.statement.model.TermKind;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static io.github.gerarc.arqueo.application.analytics.utils.constants.CardCycleCalculatorConstants.CYCLES_SHOWN;
import static io.github.gerarc.arqueo.application.analytics.utils.constants.CardCycleCalculatorConstants.MINIMUM_MARGIN;
import static io.github.gerarc.arqueo.application.analytics.utils.constants.CardCycleCalculatorConstants.NEXT_CUT_GAP_DAYS;

/**
 * How each cut of one card ledger was paid. It reads only the common model (figures, due date, movement types), so
 * every institution is judged alike. Pure.
 */
public final class CardCycleCalculator {

    private CardCycleCalculator() {
    }

    /** @param statements the statements of one card in one currency, in any order */
    public static List<CardCycle> cycles(List<CardStatement> statements) {
        List<CardStatement> ordered = statements.stream()
                .sorted(Comparator.comparing((CardStatement s) -> s.period().to())).toList();
        List<CardCycle> cycles = new ArrayList<>();
        for (int i = ordered.size() - 1; i >= 0 && cycles.size() < CYCLES_SHOWN; i--) {
            CardStatement statement = ordered.get(i);
            LocalDate cut = statement.period().to();
            Optional<CardStatement> next = i + 1 < ordered.size()
                    && !ordered.get(i + 1).period().from().isAfter(cut.plusDays(NEXT_CUT_GAP_DAYS))
                            ? Optional.of(ordered.get(i + 1)) : Optional.empty();
            cycles.add(cycle(statement, next));
        }
        return cycles;
    }

    private static CardCycle cycle(CardStatement statement, Optional<CardStatement> next) {
        LocalDate cut = statement.period().to();
        Money closing = statement.closingBalance().money();
        Money zero = Money.zero(closing.currency());
        Money asked = figure(statement, FactKind.TOTAL_PAYMENT)
                .orElseGet(() -> closing.signum() < 0 ? closing.negate() : zero);
        Optional<Money> minimum = figure(statement, FactKind.MINIMUM_PAYMENT);
        Optional<LocalDate> due = statement.terms().stream().filter(term -> term.kind() == TermKind.DUE_DATE)
                .map(term -> LocalDate.parse(term.value())).findFirst();

        List<Transaction> after = next.map(following -> following.transactions().stream()
                .filter(line -> line.date().isAfter(cut)).toList()).orElse(List.of());
        Money paid = sum(after.stream().filter(CardCycleCalculator::pays).toList(), zero);
        // A refund lowers what is owed, so it counts towards covering the cut, not as money paid.
        Money covered = sum(after.stream().filter(line -> pays(line) || refunds(line)).toList(), zero);
        Money onTime = sum(after.stream().filter(line -> pays(line) || refunds(line))
                .filter(line -> due.isEmpty() || !line.date().isAfter(due.get())).toList(), zero);
        Optional<Money> interest = next.flatMap(following -> figure(following, FactKind.INTEREST_CHARGED))
                .map(Money::negate);

        return new CardCycle(cut, due, asked, minimum, paid, interest,
                outcome(asked, minimum, due, next, covered, onTime));
    }

    private static CardPaymentOutcome outcome(Money asked, Optional<Money> minimum, Optional<LocalDate> due,
            Optional<CardStatement> next, Money covered, Money onTime) {
        if (asked.signum() <= 0) {
            return CardPaymentOutcome.NOTHING_DUE;
        }
        if (next.isEmpty()) {
            return CardPaymentOutcome.UNKNOWN;
        }
        if (due.isEmpty()) {
            return CardPaymentOutcome.NO_DUE_DATE;
        }
        if (onTime.compareTo(asked) >= 0) {
            return CardPaymentOutcome.FULL;
        }
        if (next.get().period().to().isBefore(due.get())) {
            return CardPaymentOutcome.UNKNOWN;
        }
        if (minimum.isEmpty()) {
            return CardPaymentOutcome.PARTIAL;
        }
        Money least = minimum.get();
        if (least.signum() == 0 && onTime.signum() == 0) {
            return CardPaymentOutcome.NOTHING_DUE;
        }
        if (onTime.compareTo(least) < 0) {
            return covered.compareTo(least) >= 0 ? CardPaymentOutcome.LATE : CardPaymentOutcome.SHORT;
        }
        return onTime.amount().subtract(least.amount()).compareTo(MINIMUM_MARGIN) <= 0 ? CardPaymentOutcome.MINIMUM
                : CardPaymentOutcome.PARTIAL;
    }

    /** A payment, or a credit balance moved in from another ledger of the card. */
    private static boolean pays(Transaction line) {
        return line.amount().signum() > 0 && (line.type() == TransactionType.CARD_PAYMENT
                || line.type() == TransactionType.INTERNAL_TRANSFER);
    }

    private static boolean refunds(Transaction line) {
        return line.amount().signum() > 0 && line.type() == TransactionType.CARD_REFUND;
    }

    private static Money sum(List<Transaction> lines, Money zero) {
        return lines.stream().map(Transaction::amount).reduce(zero, Money::plus);
    }

    private static Optional<Money> figure(CardStatement statement, FactKind kind) {
        return statement.facts().stream().filter(fact -> fact.kind() == kind).map(fact -> fact.value().money())
                .reduce(Money::plus);
    }
}
