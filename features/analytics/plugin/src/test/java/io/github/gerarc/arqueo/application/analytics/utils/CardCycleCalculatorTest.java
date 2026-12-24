package io.github.gerarc.arqueo.application.analytics.utils;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.analytics.model.CardCycle;
import io.github.gerarc.arqueo.domain.analytics.model.CardPaymentOutcome;
import io.github.gerarc.arqueo.domain.shared.model.Fact;
import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.statement.model.CardStatement;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Term;
import io.github.gerarc.arqueo.domain.statement.model.TermKind;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/** Invented card: asks 100.00 with a minimum of 20.00, due on the 15th of the following month. */
class CardCycleCalculatorTest {

    private static final SourceRef AT = new SourceRef("a".repeat(64), 1, 1);
    private static final Account CARD = Account.identifyByLast4(new Institution("demo"), AccountKind.CREDIT_CARD,
            "1234");

    private static CardStatement statement(int month, Transaction... lines) {
        LocalDate from = LocalDate.of(2031, month, 1);
        LocalDate to = from.plusMonths(1).minusDays(1);
        return new CardStatement("a".repeat(64), CARD, new StatementPeriod(from, to),
                new SourcedMoney(Money.of("-100.00", "USD"), AT), List.of(lines), Map.of(),
                ReconciliationStatus.RECONCILED,
                List.of(new Fact(FactKind.MINIMUM_PAYMENT, "", new SourcedMoney(Money.of("20.00", "USD"), AT))),
                List.of(new Term(TermKind.DUE_DATE, "", to.plusDays(15).toString(), AT)));
    }

    private static Transaction payment(int day, String amount) {
        return new Transaction(LocalDate.of(2031, 2, day), Money.of(amount, "USD"), "Payment",
                TransactionType.CARD_PAYMENT, Optional.empty(), Optional.empty(), AT);
    }

    private static CardPaymentOutcome firstCut(Transaction... payments) {
        List<CardCycle> cycles = CardCycleCalculator.cycles(List.of(statement(2, payments), statement(1)));
        return cycles.getLast().outcome();
    }

    @Test
    void theAmountPaidByTheDueDateDecidesTheVerdict() {
        assertThat(firstCut(payment(10, "100.00"))).isEqualTo(CardPaymentOutcome.FULL);
        assertThat(firstCut(payment(10, "50.00"))).isEqualTo(CardPaymentOutcome.PARTIAL);
        assertThat(firstCut(payment(10, "20.00"))).isEqualTo(CardPaymentOutcome.MINIMUM);
        assertThat(firstCut(payment(20, "100.00"))).isEqualTo(CardPaymentOutcome.LATE);
        assertThat(firstCut(payment(10, "5.00"))).isEqualTo(CardPaymentOutcome.SHORT);
    }

    @Test
    void theNewestCutAndACutBeforeAMissingStatementAreUnknown() {
        List<CardCycle> cycles = CardCycleCalculator.cycles(List.of(statement(1), statement(3)));

        assertThat(cycles).extracting(CardCycle::outcome)
                .containsExactly(CardPaymentOutcome.UNKNOWN, CardPaymentOutcome.UNKNOWN);
    }
}
