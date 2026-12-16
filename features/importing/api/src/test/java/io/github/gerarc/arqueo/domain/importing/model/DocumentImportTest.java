package io.github.gerarc.arqueo.domain.importing.model;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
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
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DocumentImportTest {

    private static final String HASH = "c".repeat(64);
    private static final Instant AT = Instant.parse("2026-06-01T10:00:00Z");
    private static final Account ACCOUNT =
            Account.identify(new Institution("example-bank"), AccountKind.SAVINGS, "900011112222");

    /** A statement with the given number of movements in one currency; every amount is invented. */
    private static AccountStatement statementWithRows(int rows, String currency) {
        SourceRef ref = new SourceRef(HASH, 1, 1);
        SourcedMoney zero = new SourcedMoney(Money.of("0", currency), ref);
        List<Transaction> transactions = new ArrayList<>();
        for (int i = 0; i < rows; i++) {
            transactions.add(new Transaction(LocalDate.of(2026, 2, 1 + i), Money.of("-10", currency), "Compra " + i,
                    TransactionType.PURCHASE, Optional.empty(), Optional.empty(), new SourceRef(HASH, 1, i + 2)));
        }
        return new AccountStatement(HASH, ACCOUNT,
                new StatementPeriod(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28)),
                zero, zero, transactions,
                new AccountStatementSummary(zero, zero, Optional.empty(), Optional.empty(),
                        Optional.empty(), Optional.empty()),
                ReconciliationStatus.RECONCILED);
    }

    private static List<MovementKey> keys(int count, String currency) {
        List<MovementKey> keys = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            keys.add(new MovementKey(LocalDate.of(2026, 2, 1 + i), new BigDecimal("-10"), currency,
                    "COMPRA" + i, 1));
        }
        return keys;
    }

    private static ImportedStatement imported(int ordinal, int rows, String currency) {
        return new ImportedStatement(ordinal, statementWithRows(rows, currency), keys(rows, currency));
    }

    private static DocumentImport document(List<ImportedStatement> statements, List<DocumentIssue> issues) {
        return new DocumentImport(FactIds.document(HASH), HASH, "example-parser", statements, issues, AT);
    }

    @Test
    void acceptsOneStatementAndKeepsItsOrdinalAndKeys() {
        DocumentImport document = document(List.of(imported(0, 2, "COP")), List.of());

        assertThat(document.statements()).singleElement().satisfies(statement -> {
            assertThat(statement.ordinal()).isZero();
            assertThat(statement.keys()).hasSize(2);
        });
        assertThat(document.documentId()).isEqualTo(FactIds.document(HASH));
    }

    @Test
    void acceptsSeveralStatementsOfDifferentCurrenciesInOrder() {
        DocumentImport document = document(List.of(imported(0, 2, "COP"), imported(1, 1, "USD")), List.of());

        assertThat(document.statements()).extracting(ImportedStatement::ordinal).containsExactly(0, 1);
        assertThat(document.statements()).extracting(statement -> statement.statement().currency().getCurrencyCode())
                .containsExactly("COP", "USD");
    }

    @Test
    void rejectsADocumentWithoutStatements() {
        assertThatThrownBy(() -> document(List.of(), List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("at least one statement");
    }

    @Test
    void rejectsTwoStatementsWithTheSameOrdinal() {
        assertThatThrownBy(() -> document(List.of(imported(0, 1, "COP"), imported(0, 1, "USD")), List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("share the ordinal 0");
    }

    @Test
    void acceptsAStatementWithoutMovements() {
        DocumentImport document = document(List.of(imported(0, 0, "COP")), List.of());

        assertThat(document.statements().get(0).keys()).isEmpty();
    }

    @Test
    void copiesStatementsAndIssuesSoLaterChangesDoNotLeakIn() {
        List<ImportedStatement> statements = new ArrayList<>(List.of(imported(0, 1, "COP")));
        List<DocumentIssue> issues = new ArrayList<>(List.of(
                new DocumentIssue(Severity.WARNING, "OVERLAP_MISMATCH", Map.of())));
        DocumentImport document = document(statements, issues);

        statements.clear();
        issues.clear();

        assertThat(document.statements()).hasSize(1);
        assertThat(document.issues()).hasSize(1);
    }

    @Test
    void rejectsMissingParts() {
        List<ImportedStatement> one = List.of(imported(0, 0, "COP"));
        assertThatThrownBy(() -> new DocumentImport(null, HASH, "example-parser", one, List.of(), AT))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new DocumentImport(FactIds.document(HASH), HASH, "example-parser", null,
                List.of(), AT)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new DocumentImport(FactIds.document(HASH), HASH, "example-parser", one,
                List.of(), null)).isInstanceOf(NullPointerException.class);
    }
}
