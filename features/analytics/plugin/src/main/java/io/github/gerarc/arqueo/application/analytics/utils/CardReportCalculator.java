package io.github.gerarc.arqueo.application.analytics.utils;

import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.analytics.model.CardCycle;
import io.github.gerarc.arqueo.domain.analytics.model.CardSnapshot;
import io.github.gerarc.arqueo.domain.analytics.model.DeferredPurchase;
import io.github.gerarc.arqueo.domain.shared.model.Fact;
import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.CardStatement;
import io.github.gerarc.arqueo.domain.statement.model.LineDetail;
import io.github.gerarc.arqueo.domain.statement.model.TermKind;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** The snapshot a card statement gives. Pure. */
public final class CardReportCalculator {

    private CardReportCalculator() {
    }

    public static CardSnapshot snapshot(CardStatement statement) {
        return snapshot(statement, List.of(statement));
    }

    /**
     * The statement with the history of the cuts inside a period. The statements after the period are still read:
     * they are where the payment of its last cut appears.
     *
     * @param ledger every statement of the same card and currency
     */
    public static CardSnapshot snapshot(CardStatement statement, List<CardStatement> ledger, DateRange period) {
        CardSnapshot whole = snapshot(statement, ledger);
        List<CardCycle> cycles = whole.cycles().stream()
                .filter(cycle -> period.contains(cycle.cut()) && !cycle.cut().isAfter(statement.period().to()))
                .toList();
        return new CardSnapshot(whole.account(), whole.currency(), whole.cut(), whole.dueDate(),
                whole.minimumPayment(), whole.totalPayment(), whole.creditLimit(), whole.creditAvailable(),
                whole.detailsRead(), whole.deferred(), whole.purchases(), cycles);
    }

    /** @param ledger every statement of the same card and currency */
    public static CardSnapshot snapshot(CardStatement statement, List<CardStatement> ledger) {
        List<DeferredPurchase> purchases = new ArrayList<>();
        Money deferred = Money.zero(statement.closingBalance().money().currency());
        boolean detailsRead = !statement.terms().isEmpty();
        for (Transaction line : statement.transactions()) {
            Optional<LineDetail> detail = line.detail();
            detailsRead |= detail.isPresent();
            Optional<Money> pending = detail.flatMap(LineDetail::pending).filter(money -> money.signum() != 0);
            if (pending.isPresent()) {
                deferred = deferred.plus(pending.get());
                LineDetail found = detail.get();
                purchases.add(new DeferredPurchase(line.date(), line.description(), line.amount(), found.installment(),
                        found.installments(), pending.get(), found.monthlyRate(), found.annualRate()));
            }
        }
        return new CardSnapshot(statement.account(), deferred.currency(), statement.period().to(),
                statement.terms().stream().filter(term -> term.kind() == TermKind.DUE_DATE)
                        .map(term -> LocalDate.parse(term.value())).findFirst(),
                figure(statement, FactKind.MINIMUM_PAYMENT), figure(statement, FactKind.TOTAL_PAYMENT),
                figure(statement, FactKind.CREDIT_LIMIT), figure(statement, FactKind.CREDIT_AVAILABLE),
                detailsRead, detailsRead ? Optional.of(deferred) : Optional.empty(), purchases,
                CardCycleCalculator.cycles(ledger));
    }

    private static Optional<Money> figure(CardStatement statement, FactKind kind) {
        return statement.facts().stream().filter(fact -> fact.kind() == kind).map(Fact::value)
                .map(value -> value.money()).findFirst();
    }
}
