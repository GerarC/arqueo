package io.github.gerarc.arqueo.domain.audit.model;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.importing.model.DocumentIssue.Severity;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.Currency;
import org.junit.jupiter.api.Test;

class AuditDomainTest {

    private static final UUID ACCOUNT_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final LocalDate DAY = LocalDate.of(2025, 1, 15);

    private static StatementCheck check(Optional<BigDecimal> opening, String closing, String net) {
        return new StatementCheck(ACCOUNT_ID, AccountKind.SAVINGS, Currency.getInstance("COP"),
                new StatementPeriod(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31)), "example-parser",
                "sha-check", opening, new BigDecimal(closing), new BigDecimal(net), ReconciliationStatus.RECONCILED);
    }

    private static FlaggedMovement flagged() {
        return new FlaggedMovement(ACCOUNT_ID, DAY, Money.of("-5.00", "COP"), TransactionType.UNCLASSIFIED,
                "Movement");
    }

    private static AuditReport report(List<BalanceJump> jumps, List<DuplicateGroup> duplicates,
            List<FlaggedMovement> withoutLiveSource, List<AuditIssue> issues, List<AuditDocument> documents) {
        return new AuditReport(documents, issues, List.of(), jumps, duplicates, List.of(), withoutLiveSource);
    }

    private static BalanceJump jump() {
        return new BalanceJump(ACCOUNT_ID, DAY, "Movement", Money.of("1070.00", "COP"), Money.of("1100.00", "COP"));
    }

    private static DuplicateGroup duplicate() {
        return new DuplicateGroup(ACCOUNT_ID, DAY, Money.of("-40.00", "COP"), 2, "Movement");
    }

    @Test
    void statementChecksChainOnlyWhenOpeningPlusNetEqualsClosing() {
        assertThat(check(Optional.of(new BigDecimal("1000.00")), "1050.00", "50.00").chains()).isTrue();
        assertThat(check(Optional.of(new BigDecimal("1000.00")), "1100.00", "50.00").chains()).isFalse();
        // Without a printed opening balance there is nothing to compare, so it counts as chaining.
        assertThat(check(Optional.empty(), "1100.00", "0.00").chains()).isTrue();
    }

    @Test
    void alertsCountJumpsDuplicatesUnsourcedMovementsErrorsAndRejectedDocumentsButNotUnclassified() {
        AuditReport report = report(
                List.of(jump()),
                List.of(duplicate()),
                List.of(flagged()),
                List.of(new AuditIssue("sha-a", Severity.ERROR, "code.error", Map.of()),
                        new AuditIssue("sha-a", Severity.WARNING, "code.warning", Map.of())),
                List.of(new AuditDocument("sha-a", DocumentStatus.FAILED, "example-parser", 1),
                        new AuditDocument("sha-b", DocumentStatus.IMPORTED, "example-parser", 1)));

        // 1 jump + 1 duplicate + 1 without live source + 1 error issue + 1 failed document. The unclassified
        // movement (flagged() is also listed there) and the warning and the imported document are not counted.
        assertThat(report.alerts()).isEqualTo(5);
    }

    @Test
    void severeOnlyForABalanceJumpOrAnErrorFinding() {
        AuditReport onlyDuplicatesAndWarnings = report(List.of(), List.of(duplicate()), List.of(flagged()),
                List.of(new AuditIssue("sha-a", Severity.WARNING, "code.warning", Map.of())),
                List.of(new AuditDocument("sha-a", DocumentStatus.FAILED, "example-parser", 1)));
        AuditReport withJump = report(List.of(jump()), List.of(), List.of(), List.of(), List.of());
        AuditReport withError = report(List.of(), List.of(), List.of(),
                List.of(new AuditIssue("sha-a", Severity.ERROR, "code.error", Map.of())), List.of());

        assertThat(onlyDuplicatesAndWarnings.severe()).isFalse();
        assertThat(withJump.severe()).isTrue();
        assertThat(withError.severe()).isTrue();
    }
}
