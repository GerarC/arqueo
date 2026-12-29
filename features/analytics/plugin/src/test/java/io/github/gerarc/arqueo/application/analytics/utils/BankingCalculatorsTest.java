package io.github.gerarc.arqueo.application.analytics.utils;

import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import java.util.stream.IntStream;
import java.time.YearMonth;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.analytics.model.BankCostRow;
import io.github.gerarc.arqueo.domain.analytics.model.CardSnapshot;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.shared.model.Fact;
import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatementSummary;
import io.github.gerarc.arqueo.domain.statement.model.CardStatement;
import io.github.gerarc.arqueo.domain.statement.model.LineDetail;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Invented amounts. */
class BankingCalculatorsTest {

    private static final Currency COP = Currency.getInstance("COP");
    private static final String SHA = "a".repeat(64);
    private static final LocalDate DAY = LocalDate.of(2025, 3, 10);
    private static final StatementPeriod MARCH =
            new StatementPeriod(LocalDate.of(2025, 3, 1), LocalDate.of(2025, 3, 31));
    private static final Account SAVINGS =
            Account.identify(new Institution("example"), AccountKind.SAVINGS, "0000000001");

    @Test
    void addsChargesThatAreOnlyMovementsAndNeverCountsAPrintedOneTwice() {
        AccountStatement statement = new AccountStatement(SHA, SAVINGS, MARCH, sourced("0"), sourced("0"), List.of(),
                new AccountStatementSummary(sourced("0"), sourced("0")), ReconciliationStatus.RECONCILED,
                List.of(fact(FactKind.TAX, "financial-transaction", "-40")));
        List<FlowRow> flows = List.of(flow("-40", TransactionType.FINANCIAL_TRANSACTION_TAX),
                flow("-100", TransactionType.MANAGEMENT_FEE));

        List<BankCostRow> rows = BankCostCalculator.calculate(List.of(statement), flows, COP);

        assertThat(rows).singleElement().satisfies(row -> {
            assertThat(row.year()).isEqualTo(2025);
            assertThat(row.taxes()).contains(cop("-40"));
            assertThat(row.fees()).contains(cop("-100"));
            assertThat(row.interestEarned()).isEmpty();
        });
    }

    @Test
    void theDeferredTotalIsWhatTheOwedPurchasesAddUpTo() {
        Account card = Account.identifyByLast4(new Institution("example"), AccountKind.CREDIT_CARD, "0000");
        CardStatement statement = new CardStatement(SHA, card, MARCH, sourced("-500"),
                List.of(purchase("300", "200"), purchase("100", "0")), Map.of(), ReconciliationStatus.RECONCILED,
                List.of());

        CardSnapshot snapshot = CardReportCalculator.snapshot(statement);

        assertThat(snapshot.deferred()).contains(cop("200"));
        assertThat(snapshot.purchases()).hasSize(1);
        assertThat(snapshot.dueDate()).isEmpty();
    }

    @Test
    void aStatementReadWithoutDetailsSaysNothingAboutTheDeferredTotal() {
        Account card = Account.identifyByLast4(new Institution("example"), AccountKind.CREDIT_CARD, "0000");
        CardStatement statement = new CardStatement(SHA, card, MARCH, sourced("0"), List.of(), Map.of(),
                ReconciliationStatus.RECONCILED, List.of());

        assertThat(CardReportCalculator.snapshot(statement).deferred()).isEmpty();
    }

    @Test
    void theHistoryOfACardKeepsOnlyTheCutsOfThePeriod() {
        Account card = Account.identifyByLast4(new Institution("example"), AccountKind.CREDIT_CARD, "0000");
        List<CardStatement> ledger = IntStream.rangeClosed(1, 14)
                .mapToObj(back -> YearMonth.of(2025, 1).plusMonths(back - 1L))
                .map(month -> new CardStatement(SHA, card,
                        new StatementPeriod(month.atDay(1), month.atEndOfMonth()), sourced("-100"), List.of(),
                        Map.of(), ReconciliationStatus.RECONCILED, List.of()))
                .toList();
        DateRange year = new DateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31));

        CardSnapshot snapshot = CardReportCalculator.snapshot(ledger.get(11), ledger, year);

        assertThat(snapshot.cycles()).hasSize(12)
                .allSatisfy(cycle -> assertThat(cycle.cut().getYear()).isEqualTo(2025));
    }

    private static Transaction purchase(String value, String pending) {
        return new Transaction(DAY, cop("-" + value), "Shop", TransactionType.UNCLASSIFIED, Optional.empty(),
                Optional.empty(), new SourceRef(SHA, 1, 1), Optional.of(new LineDetail(Optional.of(1),
                Optional.of(2), Optional.of(cop(pending)), Optional.empty(), Optional.empty())));
    }

    private static FlowRow flow(String amount, TransactionType type) {
        return new FlowRow(UUID.randomUUID(), SAVINGS.id(), DAY, cop(amount), type, false, "Charge");
    }

    private static Fact fact(FactKind kind, String detail, String amount) {
        return new Fact(kind, detail, sourced(amount));
    }

    private static SourcedMoney sourced(String amount) {
        return new SourcedMoney(cop(amount), new SourceRef(SHA, 1, 1));
    }

    private static Money cop(String amount) {
        return new Money(new BigDecimal(amount), COP);
    }
}
