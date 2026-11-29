package io.github.gerarc.arqueo.application.audit.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.audit.model.AuditDocument;
import io.github.gerarc.arqueo.domain.audit.model.AuditIssue;
import io.github.gerarc.arqueo.domain.audit.model.AuditReport;
import io.github.gerarc.arqueo.domain.audit.model.FlaggedMovement;
import io.github.gerarc.arqueo.domain.audit.spi.AuditQueryPort;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.importing.model.DocumentIssue.Severity;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.movement.spi.MovementQueryPort;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class GetAuditReportUseCaseTest {

    private static final DateRange JANUARY = new DateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31));
    private static final Account ACCOUNT_A =
            Account.identify(new Institution("example-bank"), AccountKind.SAVINGS, "800011110001");
    private static final Account ACCOUNT_B =
            Account.identify(new Institution("example-card"), AccountKind.CREDIT_CARD, "800022220002");
    private static final LocalDate DAY = LocalDate.of(2025, 1, 10);

    private static StatementOverview statement(Account account, String sha) {
        UUID documentId = FactIds.document(sha);
        return new StatementOverview(FactIds.statement(documentId, 1), documentId, sha, "example-parser", account,
                new StatementPeriod(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31)),
                Optional.of(new SourcedMoney(Money.of("1000.00", "COP"), new SourceRef(sha, 1, 1))),
                new SourcedMoney(Money.of("1000.00", "COP"), new SourceRef(sha, 1, 2)),
                ReconciliationStatus.RECONCILED);
    }

    private static StatementLine line(StatementOverview statement, String movementKey) {
        return new StatementLine(statement.statementId(), statement.documentId(), statement.sha256(),
                statement.period().from(), 1, FactIds.movement(statement.accountId(), movementKey),
                statement.accountId(), DAY, Money.of("-5.00", "COP"), "Movement " + movementKey, Optional.empty(),
                new SourceRef(statement.sha256(), 1, 1));
    }

    private static FlaggedMovement flagged(Account account) {
        return new FlaggedMovement(FactIds.account(account), DAY, Money.of("-5.00", "COP"),
                TransactionType.UNCLASSIFIED, "Movement");
    }

    private static AuditDocument document(String sha) {
        return new AuditDocument(sha, DocumentStatus.IMPORTED, "example-parser", 1);
    }

    private static AuditIssue issue(String sha) {
        return new AuditIssue(sha, Severity.ERROR, "code.error", Map.of());
    }

    private final StatementOverview statementA = statement(ACCOUNT_A, "sha-a");
    private final StatementOverview statementB = statement(ACCOUNT_B, "sha-b");

    /** Fake ports: a stored document and finding per statement, plus one document that holds no statement. */
    private GetAuditReportUseCase useCase() {
        AuditQueryPort audit = new AuditQueryPort() {
            @Override
            public List<AuditDocument> findDocuments() {
                return List.of(document("sha-a"), document("sha-b"), document("sha-orphan"));
            }

            @Override
            public List<AuditIssue> findIssues() {
                return List.of(issue("sha-a"), issue("sha-b"));
            }

            @Override
            public List<FlaggedMovement> findUnclassified(DateRange range) {
                return List.of(flagged(ACCOUNT_A), flagged(ACCOUNT_B));
            }

            @Override
            public List<FlaggedMovement> findWithoutLiveSource() {
                return List.of(flagged(ACCOUNT_A), flagged(ACCOUNT_B));
            }
        };
        StatementQueryPort statements = new StatementQueryPort() {
            @Override
            public List<StatementOverview> findOverviews() {
                return List.of(statementA, statementB);
            }

            @Override
            public List<Statement> findBySha256(String sha256) {
                return List.of();
            }
        };
        MovementQueryPort movements = (accountId, range) -> List.of(line(statementA, "a"), line(statementB, "b"));
        return new GetAuditReportUseCase(audit, statements, movements);
    }

    @Test
    void accountScopeLimitsStatementsDocumentsFindingsAndFlaggedMovementsToThatAccount() {
        AuditReport report = useCase().getAuditReport(JANUARY, Set.of(FactIds.account(ACCOUNT_A)));

        assertThat(report.statements()).extracting(check -> check.sha256()).containsExactly("sha-a");
        assertThat(report.documents()).extracting(AuditDocument::sha256).containsExactly("sha-a");
        assertThat(report.issues()).extracting(AuditIssue::sha256).containsExactly("sha-a");
        assertThat(report.unclassified()).extracting(FlaggedMovement::accountId)
                .containsExactly(FactIds.account(ACCOUNT_A));
        assertThat(report.withoutLiveSource()).extracting(FlaggedMovement::accountId)
                .containsExactly(FactIds.account(ACCOUNT_A));
    }

    @Test
    void emptyScopeIncludesEveryAccountAndEveryLiveDocument() {
        AuditReport report = useCase().getAuditReport(JANUARY, Set.of());

        assertThat(report.statements()).hasSize(2);
        assertThat(report.documents()).extracting(AuditDocument::sha256)
                .containsExactlyInAnyOrder("sha-a", "sha-b", "sha-orphan");
        assertThat(report.issues()).hasSize(2);
        assertThat(report.unclassified()).hasSize(2);
        assertThat(report.withoutLiveSource()).hasSize(2);
    }
}
