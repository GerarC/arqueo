package io.github.gerarc.arqueo.domain.importing.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatementSummary;
import io.github.gerarc.arqueo.domain.statement.model.MovementKey;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class DocumentImportTest {

    private static final String HASH = "c".repeat(64);
    private static final Instant AT = Instant.parse("2026-06-01T10:00:00Z");

    private static AccountStatement statementWithRows(int rows) {
        SourceRef ref = new SourceRef(HASH, 1, 1);
        SourcedMoney zero = new SourcedMoney(Money.of("0", "COP"), ref);
        List<Transaction> transactions = new ArrayList<>();
        for (int i = 0; i < rows; i++) {
            transactions.add(new Transaction(LocalDate.of(2026, 2, 1 + i), Money.of("-10", "COP"), "Compra " + i,
                    TransactionType.PURCHASE, Optional.empty(), Optional.empty(), new SourceRef(HASH, 1, i + 2)));
        }
        Account account = Account.identify(new Institution("example-bank"), AccountKind.SAVINGS, "900011112222");
        return new AccountStatement(HASH, account,
                new StatementPeriod(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28)),
                zero, zero, transactions,
                new AccountStatementSummary(zero, zero, Optional.empty(), Optional.empty(),
                        Optional.empty(), Optional.empty()),
                ReconciliationStatus.RECONCILED);
    }

    private static List<MovementKey> keys(int count) {
        List<MovementKey> keys = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            keys.add(new MovementKey(LocalDate.of(2026, 2, 1 + i), new java.math.BigDecimal("-10"), "COP",
                    "COMPRA" + i, 1));
        }
        return keys;
    }

    @Test
    void acceptsOneKeyPerTransaction() {
        DocumentImport document = new DocumentImport(FactIds.document(HASH), HASH, "example-parser",
                statementWithRows(2), keys(2), List.of(), AT);

        assertThat(document.keys()).hasSize(2);
        assertThat(document.documentId()).isEqualTo(FactIds.document(HASH));
    }

    @Test
    void rejectsFewerOrMoreKeysThanTransactions() {
        assertThatThrownBy(() -> new DocumentImport(FactIds.document(HASH), HASH, "example-parser",
                statementWithRows(2), keys(1), List.of(), AT))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new DocumentImport(FactIds.document(HASH), HASH, "example-parser",
                statementWithRows(2), keys(3), List.of(), AT))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void acceptsAStatementWithoutMovements() {
        DocumentImport document = new DocumentImport(FactIds.document(HASH), HASH, "example-parser",
                statementWithRows(0), List.of(), List.of(), AT);

        assertThat(document.keys()).isEmpty();
    }

    @Test
    void copiesKeysAndIssuesSoLaterChangesDoNotLeakIn() {
        List<MovementKey> keys = new ArrayList<>(keys(1));
        List<DocumentIssue> issues = new ArrayList<>(List.of(
                new DocumentIssue(DocumentIssue.Severity.WARNING, "OVERLAP_MISMATCH", java.util.Map.of())));
        DocumentImport document = new DocumentImport(FactIds.document(HASH), HASH, "example-parser",
                statementWithRows(1), keys, issues, AT);

        keys.clear();
        issues.clear();

        assertThat(document.keys()).hasSize(1);
        assertThat(document.issues()).hasSize(1);
    }

    @Test
    void rejectsMissingParts() {
        assertThatThrownBy(() -> new DocumentImport(null, HASH, "example-parser", statementWithRows(0),
                List.of(), List.of(), AT)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new DocumentImport(FactIds.document(HASH), HASH, "example-parser", null,
                List.of(), List.of(), AT)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new DocumentImport(FactIds.document(HASH), HASH, "example-parser",
                statementWithRows(0), List.of(), List.of(), null)).isInstanceOf(NullPointerException.class);
    }
}
