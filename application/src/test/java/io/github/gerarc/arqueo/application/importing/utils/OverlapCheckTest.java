package io.github.gerarc.arqueo.application.importing.utils;

import io.github.gerarc.arqueo.application.importing.utils.constants.OverlapCheckConstants;
import io.github.gerarc.arqueo.domain.importing.model.DocumentIssue;
import io.github.gerarc.arqueo.domain.importing.model.OverlappingStatement;
import io.github.gerarc.arqueo.domain.importing.model.Severity;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.MovementKey;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.statement.utils.MovementKeys;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class OverlapCheckTest {

    private static final String SHA = "a".repeat(64);
    private static final StatementPeriod JANUARY =
            new StatementPeriod(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));

    private static LocalDate jan(int day) {
        return LocalDate.of(2026, 1, day);
    }

    private static Transaction row(LocalDate date, String amount, String description, int line) {
        return new Transaction(date, Money.of(amount, "COP"), description, TransactionType.PURCHASE,
                Optional.empty(), Optional.empty(), new SourceRef(SHA, 1, line));
    }

    private static List<MovementKey> keys(Transaction... rows) {
        return MovementKeys.of(List.of(rows));
    }

    private static OverlappingStatement other(String seed, StatementPeriod period, List<MovementKey> keys) {
        UUID document = FactIds.document(seed.repeat(64));
        return new OverlappingStatement(FactIds.statement(document, 1), document, period, keys);
    }

    @Test
    void statementsThatAgreeOnTheSharedDaysGiveNoWarning() {
        List<MovementKey> mine = keys(row(jan(3), "-100", "Compra Ejemplo", 1), row(jan(9), "250", "Abono", 2));
        OverlappingStatement theirs = other("b", new StatementPeriod(jan(1), LocalDate.of(2026, 2, 28)),
                keys(row(jan(3), "-100", "Compra Ejemplo", 1), row(jan(9), "250", "Abono", 2)));

        assertThat(OverlapCheck.check(JANUARY, mine, List.of(theirs))).isEmpty();
    }

    @Test
    void aMissingRowAndAnExtraRowAreCountedOnEachSide() {
        List<MovementKey> mine = keys(row(jan(3), "-100", "Alfa", 1), row(jan(9), "-200", "Beta", 2));
        OverlappingStatement theirs = other("c", JANUARY,
                keys(row(jan(3), "-100", "Alfa", 1), row(jan(12), "-300", "Gamma", 2)));

        List<DocumentIssue> issues = OverlapCheck.check(JANUARY, mine, List.of(theirs));

        assertThat(issues).singleElement().satisfies(issue -> {
            assertThat(issue.severity()).isEqualTo(Severity.WARNING);
            assertThat(issue.code()).isEqualTo(OverlapCheckConstants.OVERLAP_MISMATCH);
            assertThat(issue.params())
                    .containsEntry("otherDocumentId", theirs.documentId().toString())
                    .containsEntry("from", "2026-01-01")
                    .containsEntry("to", "2026-01-31")
                    .containsEntry("onlyInThis", "1")
                    .containsEntry("onlyInOther", "1");
        });
    }

    @Test
    void onlyTheSharedWindowIsCompared() {
        StatementPeriod mine = JANUARY;
        StatementPeriod theirs = new StatementPeriod(jan(20), LocalDate.of(2026, 2, 28));
        List<MovementKey> mineKeys = keys(row(jan(25), "-10", "Dentro", 1), row(jan(2), "-5", "Solo aqui", 2));
        OverlappingStatement otherStatement = other("d", theirs,
                keys(row(jan(25), "-10", "Dentro", 1), row(jan(2), "-99", "Fuera de la ventana", 2),
                        row(LocalDate.of(2026, 2, 10), "-1", "Solo alla", 3)));

        // Rows of January 2 and February 10 are outside [January 20, January 31]: nothing to compare there.
        assertThat(OverlapCheck.check(mine, mineKeys, List.of(otherStatement))).isEmpty();
    }

    @Test
    void severalDisagreeingStatementsGiveOneWarningEach() {
        List<MovementKey> mine = keys(row(jan(4), "-100", "Alfa", 1));
        OverlappingStatement first = other("e", JANUARY, keys(row(jan(4), "-101", "Alfa", 1)));
        OverlappingStatement second = other("f", JANUARY, keys(row(jan(4), "-100", "Alfa", 1),
                row(jan(5), "-7", "Extra", 2)));

        List<DocumentIssue> issues = OverlapCheck.check(JANUARY, mine, List.of(first, second));

        assertThat(issues).hasSize(2);
        assertThat(issues).extracting(issue -> issue.params().get("otherDocumentId"))
                .containsExactly(first.documentId().toString(), second.documentId().toString());
    }

    @Test
    void aStatementWithoutOverlappingDaysIsNotCompared() {
        List<MovementKey> mine = keys(row(jan(4), "-100", "Alfa", 1));
        OverlappingStatement february = other("g", new StatementPeriod(LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 2, 28)), keys(row(LocalDate.of(2026, 2, 4), "-999", "Otro", 1)));

        assertThat(OverlapCheck.check(JANUARY, mine, List.of(february))).isEmpty();
    }

    @Test
    void noOverlappingStatementGivesNoWarning() {
        assertThat(OverlapCheck.check(JANUARY, keys(row(jan(4), "-100", "Alfa", 1)), List.of())).isEmpty();
    }
}
