package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.parser.mapper;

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
        AccountStatement domain = ParsedStatementMapper.toDomain(statement("USD", "120.00"), "f".repeat(64));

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
}
