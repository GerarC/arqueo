package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.parser.mapper;

import java.util.Optional;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.TermType;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ProductKind;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedUnits;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedTerm;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedFigure;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.FigureKind;
import io.github.gerarc.arqueo.domain.statement.model.FundStatement;
import io.github.gerarc.arqueo.domain.statement.model.CardStatement;
import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.MovementKind;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedStatement;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedTransaction;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.Position;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ParsedStatementMapperTest {

    private static ParsedStatement statement(String currency, String closing) {
        return new ParsedStatement("demo-bank", "0000123456", LocalDate.of(2031, 1, 1), LocalDate.of(2031, 1, 31),
                currency, new BigDecimal("100.00"), new Position(1, 3), new BigDecimal(closing), new Position(1, 9),
                List.of(new ParsedTransaction(LocalDate.of(2031, 1, 5), new BigDecimal("-10.00"), "Shop",
                                MovementKind.EXPENSE, new Position(1, 4)),
                        new ParsedTransaction(LocalDate.of(2031, 1, 6), new BigDecimal("30.00"), "Move",
                                MovementKind.INTERNAL_TRANSFER, new Position(1, 5))));
    }

    @Test
    void aStatementThatAddsUpBecomesAReconciledAccountStatementWithSources() {
        AccountStatement domain = (AccountStatement) ParsedStatementMapper.toDomain(statement("USD", "120.00"),
                "f".repeat(64));

        assertThat(domain.reconciliation()).isEqualTo(ReconciliationStatus.RECONCILED);
        assertThat(domain.transactions()).extracting(t -> t.type())
                .containsExactly(TransactionType.PURCHASE, TransactionType.INTERNAL_TRANSFER);
        assertThat(domain.transactions().getFirst().source().line()).isEqualTo(4);
        assertThat(domain.account().last4()).isEqualTo("3456");
    }

    @Test
    void theApplicationRejectsAStatementWhoseBalancesDoNotAddUp() {
        assertThatThrownBy(() -> ParsedStatementMapper.toDomain(statement("USD", "999.00"), "f".repeat(64)))
                .isInstanceOf(StatementReconciliationException.class);
    }

    @Test
    void anUnknownCurrencyIsAParseError() {
        assertThatThrownBy(() -> ParsedStatementMapper.toDomain(statement("ZZZ", "120.00"), "f".repeat(64)))
                .isInstanceOf(StatementParseException.class);
    }

    /** An invented card: it owed 100.00, bought for 40.00 and paid 100.00. */
    private static ParsedStatement card(FigureKind kind, String figure) {
        return new ParsedStatement("demo-bank", "0000 0000 0000 1234", LocalDate.of(2031, 1, 1),
                LocalDate.of(2031, 1, 31), "USD", new BigDecimal("-100.00"), new Position(1, 3),
                new BigDecimal("-40.00"), new Position(1, 9),
                List.of(new ParsedTransaction(LocalDate.of(2031, 1, 5), new BigDecimal("-40.00"), "Shop",
                                MovementKind.EXPENSE, new Position(1, 4)),
                        new ParsedTransaction(LocalDate.of(2031, 1, 6), new BigDecimal("100.00"), "Payment",
                                MovementKind.INTERNAL_TRANSFER, new Position(1, 5))),
                ProductKind.CREDIT_CARD,
                List.of(new ParsedFigure(kind, "", new BigDecimal(figure), new Position(1, 6))),
                List.of(new ParsedTerm(TermType.DUE_DATE, "", "2031-02-10", new Position(1, 7))),
                Optional.empty());
    }

    @Test
    void aCardBecomesACardStatementWithTheCommonFiguresAndDates() {
        CardStatement domain = (CardStatement) ParsedStatementMapper.toDomain(
                card(FigureKind.TOTAL_PAYMENT, "40.00"), "f".repeat(64));

        assertThat(domain.account().kind()).isEqualTo(AccountKind.CREDIT_CARD);
        assertThat(domain.account().last4()).isEqualTo("1234");
        assertThat(domain.openingBalance().money().amount()).isEqualByComparingTo("-100.00");
        assertThat(domain.transactions()).extracting(t -> t.type())
                .containsExactly(TransactionType.PURCHASE, TransactionType.CARD_PAYMENT);
        assertThat(domain.facts()).extracting(f -> f.kind()).containsExactly(FactKind.TOTAL_PAYMENT);
        assertThat(domain.terms()).extracting(term -> term.value()).containsExactly("2031-02-10");
    }

    @Test
    void aFigureTheProductDoesNotHaveOrWithTheWrongSignIsRefused() {
        assertThatThrownBy(() -> ParsedStatementMapper.toDomain(card(FigureKind.INVESTMENT_RETURN, "1.00"),
                "f".repeat(64))).isInstanceOf(StatementParseException.class);
        assertThatThrownBy(() -> ParsedStatementMapper.toDomain(card(FigureKind.FEE_CHARGED, "1.00"),
                "f".repeat(64))).isInstanceOf(StatementParseException.class);
    }

    @Test
    void theReturnOfAFundCountsInItsBalance() {
        Position at = new Position(1, 2);
        ParsedStatement fund = new ParsedStatement("demo-bank", "000999", LocalDate.of(2031, 1, 1),
                LocalDate.of(2031, 1, 31), "USD", new BigDecimal("100.00"), at, new BigDecimal("155.00"), at,
                List.of(new ParsedTransaction(LocalDate.of(2031, 1, 5), new BigDecimal("50.00"), "Deposit", at)),
                ProductKind.INVESTMENT_FUND,
                List.of(new ParsedFigure(FigureKind.INVESTMENT_RETURN, "", new BigDecimal("5.00"), at)), List.of(),
                Optional.of(new ParsedUnits(new BigDecimal("10"), at, new BigDecimal("15"), at,
                        new BigDecimal("10.333333"), at, Optional.empty(), Optional.empty())));

        FundStatement domain = (FundStatement) ParsedStatementMapper.toDomain(fund, "f".repeat(64));

        assertThat(domain.transactions()).extracting(t -> t.type()).containsExactly(TransactionType.FUND_DEPOSIT);
        assertThat(domain.netReturnPercent()).isEmpty();
    }
}
