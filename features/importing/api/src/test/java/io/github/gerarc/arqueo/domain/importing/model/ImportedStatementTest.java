package io.github.gerarc.arqueo.domain.importing.model;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.statement.model.*;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatementSummary;
import io.github.gerarc.arqueo.domain.statement.model.MovementKey;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ImportedStatementTest {

    private static final String HASH = "c".repeat(64);
    private static final Account ACCOUNT =
            Account.identify(new Institution("example-bank"), AccountKind.SAVINGS, "900011112222");

    private static AccountStatement statementWithRows(int rows) {
        SourceRef ref = new SourceRef(HASH, 1, 1);
        SourcedMoney zero = new SourcedMoney(Money.of("0", "COP"), ref);
        List<Transaction> transactions = new ArrayList<>();
        for (int i = 0; i < rows; i++) {
            transactions.add(new Transaction(LocalDate.of(2026, 2, 1 + i), Money.of("-10", "COP"), "Compra " + i,
                    TransactionType.PURCHASE, Optional.empty(), Optional.empty(), new SourceRef(HASH, 1, i + 2)));
        }
        return new AccountStatement(HASH, ACCOUNT,
                new StatementPeriod(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28)),
                zero, zero, transactions,
                new AccountStatementSummary(zero, zero, Optional.empty(), Optional.empty(),
                        Optional.empty(), Optional.empty()),
                ReconciliationStatus.RECONCILED);
    }

    private static List<MovementKey> keys(int count) {
        List<MovementKey> keys = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            keys.add(new MovementKey(LocalDate.of(2026, 2, 1 + i), new BigDecimal("-10"), "COP", "COMPRA" + i, 1));
        }
        return keys;
    }

    @Test
    void acceptsOneKeyPerTransaction() {
        ImportedStatement statement = new ImportedStatement(0, statementWithRows(2), keys(2));

        assertThat(statement.ordinal()).isZero();
        assertThat(statement.keys()).hasSize(2);
    }

    @Test
    void rejectsFewerKeysThanTransactions() {
        assertThatThrownBy(() -> new ImportedStatement(0, statementWithRows(2), keys(1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("one entry per transaction");
    }

    @Test
    void rejectsMoreKeysThanTransactions() {
        assertThatThrownBy(() -> new ImportedStatement(0, statementWithRows(2), keys(3)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("one entry per transaction");
    }

    @Test
    void acceptsAStatementWithoutMovementsAndNoKeys() {
        ImportedStatement statement = new ImportedStatement(0, statementWithRows(0), List.of());

        assertThat(statement.keys()).isEmpty();
    }

    @Test
    void rejectsANegativeOrdinal() {
        assertThatThrownBy(() -> new ImportedStatement(-1, statementWithRows(0), List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("0-based");
    }

    @Test
    void rejectsAMissingStatement() {
        assertThatThrownBy(() -> new ImportedStatement(0, null, List.of()))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void copiesKeysSoLaterChangesDoNotLeakIn() {
        List<MovementKey> keys = new ArrayList<>(keys(1));
        ImportedStatement statement = new ImportedStatement(0, statementWithRows(1), keys);

        keys.clear();

        assertThat(statement.keys()).hasSize(1);
    }
}
