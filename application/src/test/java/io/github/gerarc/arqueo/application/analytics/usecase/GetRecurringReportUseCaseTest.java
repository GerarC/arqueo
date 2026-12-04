package io.github.gerarc.arqueo.application.analytics.usecase;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GetRecurringReportUseCaseTest {

    private static final Currency COP = Currency.getInstance("COP");
    private static final Currency USD = Currency.getInstance("USD");
    private static final Institution BANK = new Institution("example-bank");
    private static final Account SAVINGS_A = Account.identify(BANK, AccountKind.SAVINGS, "800000000001");
    private static final Account SAVINGS_B = Account.identify(BANK, AccountKind.SAVINGS, "800000000002");
    private static final Account CARD = Account.identifyByLast4(BANK, AccountKind.CREDIT_CARD, "1234");
    private static final SummaryQuery QUERY = new SummaryQuery(COP,
            new DateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31)));

    /** A stored statement with an invented closing balance in the given currency, covering the given period. */
    private static StatementOverview overview(String sha, Account account, Currency currency, String closing,
            LocalDate from, LocalDate to) {
        UUID documentId = FactIds.document(sha);
        return new StatementOverview(FactIds.statement(documentId, 1), documentId, sha, "example-parser", account,
                new StatementPeriod(from, to), Optional.empty(),
                new SourcedMoney(new Money(new java.math.BigDecimal(closing), currency), new SourceRef(sha, 1, 2)),
                ReconciliationStatus.RECONCILED);
    }

    private static StatementQueryPort statementsOf(List<StatementOverview> overviews) {
        return new StatementQueryPort() {
            @Override
            public List<StatementOverview> findOverviews() {
                return overviews;
            }

            @Override
            public List<Statement> findBySha256(String sha256) {
                return List.of();
            }
        };
    }

    @Test
    void startingBalanceSumsOnlyTheLatestStatementOfEachSavingsAccount() {
        var useCase = new GetRecurringReportUseCase((currency, range) -> List.of(),
                statementsOf(List.of(
                        overview("a-old", SAVINGS_A, COP, "500.00", LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31)),
                        overview("a-new", SAVINGS_A, COP, "1000.00", LocalDate.of(2025, 2, 1), LocalDate.of(2025, 2, 28)),
                        overview("b-only", SAVINGS_B, COP, "250.00", LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31)))));

        assertThat(useCase.getRecurringReport(QUERY).startingBalance().amount()).isEqualByComparingTo("1250");
    }

    @Test
    void startingBalanceLeavesOutCardAndOtherCurrencies() {
        var useCase = new GetRecurringReportUseCase((currency, range) -> List.of(),
                statementsOf(List.of(
                        overview("a", SAVINGS_A, COP, "1000.00", LocalDate.of(2025, 2, 1), LocalDate.of(2025, 2, 28)),
                        overview("card", CARD, COP, "7777.00", LocalDate.of(2025, 2, 1), LocalDate.of(2025, 2, 28)),
                        overview("usd", SAVINGS_B, USD, "888.00", LocalDate.of(2025, 2, 1), LocalDate.of(2025, 2, 28)))));

        assertThat(useCase.getRecurringReport(QUERY).startingBalance().amount()).isEqualByComparingTo("1000");
    }
}
