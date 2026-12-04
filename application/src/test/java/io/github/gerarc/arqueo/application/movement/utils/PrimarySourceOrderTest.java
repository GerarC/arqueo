package io.github.gerarc.arqueo.application.movement.utils;

import io.github.gerarc.arqueo.application.movement.utils.constants.PrimarySourceOrderConstants;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PrimarySourceOrderTest {

    private static final UUID ACCOUNT = FactIds.account("example-bank", "SAVINGS", "b".repeat(64));
    private static final UUID MOVEMENT = FactIds.movement(ACCOUNT, "same-movement");

    private static StatementLine line(String sha, LocalDate periodFrom, int rowOrdinal) {
        UUID documentId = FactIds.document(sha);
        return new StatementLine(FactIds.statement(documentId, 1), documentId, sha, periodFrom, rowOrdinal,
                MOVEMENT, ACCOUNT, LocalDate.of(2025, 1, 15), Money.of("-5.00", "COP"), "Pago",
                Optional.empty(), new SourceRef(sha, 1, rowOrdinal));
    }

    @Test
    void theEarliestPeriodStartComesFirst() {
        StatementLine later = line("a".repeat(64), LocalDate.of(2025, 1, 1), 1);
        StatementLine earlier = line("f".repeat(64), LocalDate.of(2024, 12, 1), 1);

        List<StatementLine> ordered = List.of(later, earlier).stream()
                .sorted(PrimarySourceOrderConstants.COMPARATOR).toList();

        assertThat(ordered).containsExactly(earlier, later);
    }

    @Test
    void whenThePeriodStartIsTheSameTheSmallerSha256ComesFirst() {
        StatementLine second = line("b".repeat(64), LocalDate.of(2025, 1, 1), 1);
        StatementLine first = line("a".repeat(64), LocalDate.of(2025, 1, 1), 9);

        List<StatementLine> ordered = List.of(second, first).stream()
                .sorted(PrimarySourceOrderConstants.COMPARATOR).toList();

        assertThat(ordered).containsExactly(first, second);
    }

    @Test
    void whenPeriodAndHashAreTheSameTheSmallerRowOrdinalComesFirst() {
        StatementLine row3 = line("c".repeat(64), LocalDate.of(2025, 1, 1), 3);
        StatementLine row2 = line("c".repeat(64), LocalDate.of(2025, 1, 1), 2);

        List<StatementLine> ordered = List.of(row3, row2).stream()
                .sorted(PrimarySourceOrderConstants.COMPARATOR).toList();

        assertThat(ordered).containsExactly(row2, row3);
    }
}
