package io.github.gerarc.arqueo.application.audit.utils;

import io.github.gerarc.arqueo.application.audit.utils.helpers.AuditCalculator;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.audit.model.BalanceJump;
import io.github.gerarc.arqueo.domain.audit.model.DuplicateGroup;
import io.github.gerarc.arqueo.domain.audit.model.StatementCheck;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class AuditCalculatorTest {

    private static final Account SAVINGS =
            Account.identify(new Institution("example-bank"), AccountKind.SAVINGS, "800099990001");
    private static final UUID SAVINGS_ID = SAVINGS.id();
    private static final DateRange JANUARY = new DateRange(d(1), d(31));

    private static LocalDate d(int day) {
        return LocalDate.of(2025, 1, day);
    }

    /** A statement with invented opening and closing balances, covering the given days. */
    private static StatementOverview statement(String sha, LocalDate from, LocalDate to) {
        UUID documentId = FactIds.document(sha);
        return new StatementOverview(FactIds.statement(documentId, 1), documentId, sha, "example-parser", SAVINGS,
                new StatementPeriod(from, to),
                Optional.of(new SourcedMoney(Money.of("1000.00", "COP"), new SourceRef(sha, 1, 1))),
                new SourcedMoney(Money.of("1070.00", "COP"), new SourceRef(sha, 1, 2)),
                ReconciliationStatus.RECONCILED);
    }

    private static StatementLine describedLine(StatementOverview statement, int row, String movementKey,
            String description) {
        return new StatementLine(statement.statementId(), statement.documentId(), statement.sha256(),
                statement.period().from(), row, FactIds.movement(SAVINGS_ID, movementKey), statement.accountId(),
                d(10), Money.of("-40.00", "COP"), description, Optional.empty(),
                new SourceRef(statement.sha256(), 1, row));
    }

    /** A line of a statement; the movement key identifies the movement, a null balance means none is printed. */
    private static StatementLine line(StatementOverview statement, int row, String movementKey, LocalDate date,
            String amount, String balanceAfter) {
        return new StatementLine(statement.statementId(), statement.documentId(), statement.sha256(),
                statement.period().from(), row, FactIds.movement(SAVINGS_ID, movementKey), statement.accountId(),
                date, Money.of(amount, "COP"), "Movement " + row,
                balanceAfter == null ? Optional.empty() : Optional.of(Money.of(balanceAfter, "COP")),
                new SourceRef(statement.sha256(), 1, row));
    }

    @Test
    void balanceJumpReportsLineWhosePrintedBalanceDoesNotFollowThePrevious() {
        StatementOverview statement = statement("sha-jump", d(1), d(31));
        List<StatementLine> lines = List.of(
                line(statement, 1, "first", d(2), "20.00", "1020.00"),
                line(statement, 2, "second", d(3), "50.00", "1100.00"));

        List<BalanceJump> jumps = AuditCalculator.balanceJumps(lines);

        assertThat(jumps).hasSize(1);
        assertThat(jumps.getFirst().date()).isEqualTo(d(3));
        assertThat(jumps.getFirst().expected().amount()).isEqualByComparingTo("1070.00");
        assertThat(jumps.getFirst().printed().amount()).isEqualByComparingTo("1100.00");
    }

    @Test
    void balanceJumpsReportsNothingWhenBalancesChain() {
        StatementOverview statement = statement("sha-chain", d(1), d(31));
        List<StatementLine> lines = List.of(
                line(statement, 1, "first", d(2), "20.00", "1020.00"),
                line(statement, 2, "second", d(3), "50.00", "1070.00"));

        assertThat(AuditCalculator.balanceJumps(lines)).isEmpty();
    }

    @Test
    void balanceJumpsIgnoresLinesOfOtherStatementsAndLinesWithoutBalance() {
        StatementOverview first = statement("sha-first", d(1), d(31));
        StatementOverview second = statement("sha-second", d(1), d(31));
        List<StatementLine> lines = List.of(
                line(first, 1, "a", d(2), "20.00", "1020.00"),
                // First line of its statement: no previous balance in the same statement, so nothing to compare.
                line(second, 1, "b", d(3), "10.00", "9999.00"),
                line(first, 2, "c", d(4), "5.00", null),
                // The previous line of the same statement prints no balance, so this one is not compared.
                line(first, 3, "d", d(5), "5.00", "1025.00"));

        assertThat(AuditCalculator.balanceJumps(lines)).isEmpty();
    }

    @Test
    void duplicatesGroupsDistinctMovementsAndCountsASharedMovementOnce() {
        StatementOverview first = statement("sha-dup-1", d(1), d(31));
        StatementOverview second = statement("sha-dup-2", d(1), d(31));
        List<StatementLine> lines = List.of(
                line(first, 1, "a", d(10), "-40.00", null),
                line(first, 2, "b", d(10), "-40.00", null),
                // The same movement as "a", listed again by another statement: it must not form a third copy.
                line(second, 1, "a", d(10), "-40.00", null));

        List<DuplicateGroup> groups = AuditCalculator.duplicates(lines, JANUARY);

        assertThat(groups).hasSize(1);
        assertThat(groups.getFirst().count()).isEqualTo(2);
        assertThat(groups.getFirst().date()).isEqualTo(d(10));
        assertThat(groups.getFirst().amount().amount()).isEqualByComparingTo("-40.00");
    }

    @Test
    void duplicatesDoNotGroupDifferentMerchantsThatChargeTheSameAmountTheSameDay() {
        StatementOverview statement = statement("sha-merchants", d(1), d(31));
        List<StatementLine> lines = List.of(describedLine(statement, 1, "a", "BAKERY NORTH"),
                describedLine(statement, 2, "b", "PHARMACY SOUTH"));

        assertThat(AuditCalculator.duplicates(lines, JANUARY)).isEmpty();
    }

    @Test
    void duplicatesIgnoresMovementsDatedOutsideTheRange() {
        StatementOverview statement = statement("sha-out", d(1), d(31));
        LocalDate february = LocalDate.of(2025, 2, 2);
        List<StatementLine> lines = List.of(
                line(statement, 1, "a", february, "-15.00", null),
                line(statement, 2, "b", february, "-15.00", null));

        assertThat(AuditCalculator.duplicates(lines, JANUARY)).isEmpty();
    }

    @Test
    void statementChecksKeepsOnlyOverlappingStatementsAndSumsTheirLines() {
        StatementOverview inRange = statement("sha-in", d(5), d(10));
        StatementOverview outOfRange = statement("sha-out-of-range", LocalDate.of(2025, 2, 1),
                LocalDate.of(2025, 2, 28));
        List<StatementLine> lines = List.of(
                line(inRange, 1, "a", d(6), "100.00", "1100.00"),
                line(inRange, 2, "b", d(7), "-30.00", "1070.00"),
                line(outOfRange, 1, "c", LocalDate.of(2025, 2, 3), "999.00", null));

        List<StatementCheck> checks =
                AuditCalculator.statementChecks(List.of(inRange, outOfRange), lines, JANUARY);

        assertThat(checks).hasSize(1);
        assertThat(checks.getFirst().sha256()).isEqualTo("sha-in");
        assertThat(checks.getFirst().net()).isEqualByComparingTo("70.00");
    }
}
