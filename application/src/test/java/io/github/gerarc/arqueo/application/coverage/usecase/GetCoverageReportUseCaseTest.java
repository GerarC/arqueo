package io.github.gerarc.arqueo.application.coverage.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.coverage.model.CoverageReport;
import io.github.gerarc.arqueo.domain.importing.model.DocumentOverview;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentQueryPort;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class GetCoverageReportUseCaseTest {

    private static final String SHA = "5".repeat(64);
    private static final String REJECTED_SHA = "6".repeat(64);
    private static final Account SAVINGS =
            Account.identify(new Institution("example-bank"), AccountKind.SAVINGS, "900011112222");

    private static SourcedMoney sourced(String sha, String amount) {
        return new SourcedMoney(Money.of(amount, "COP"), new SourceRef(sha, 1, 1));
    }

    private static StatementOverview january(String sha) {
        UUID documentId = FactIds.document(sha);
        return new StatementOverview(FactIds.statement(documentId, 1), documentId, sha, "example-parser", SAVINGS,
                new StatementPeriod(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31)),
                sourced(sha, "100"), sourced(sha, "150"), ReconciliationStatus.RECONCILED);
    }

    /** In-memory stand-in for the statement reads; it only hands back what it was given. */
    private record FakeStatements(List<StatementOverview> overviews) implements StatementQueryPort {
        @Override
        public List<StatementOverview> findOverviews() {
            return overviews;
        }

        @Override
        public Optional<io.github.gerarc.arqueo.domain.statement.model.SourceDocument> findBySha256(String sha256) {
            return Optional.empty();
        }
    }

    /** In-memory stand-in for the document reads; it only hands back what it was given. */
    private record FakeDocuments(List<DocumentOverview> rejected) implements DocumentQueryPort {
        @Override
        public List<DocumentOverview> findRejected() {
            return rejected;
        }
    }

    @Test
    void reportsTheCoverageOfTheStoredStatements() {
        GetCoverageReportUseCase useCase = new GetCoverageReportUseCase(
                new FakeStatements(List.of(january(SHA))), new FakeDocuments(List.of()));

        CoverageReport report = useCase.getCoverageReport();

        assertThat(report.accounts()).singleElement().satisfies(coverage -> {
            assertThat(coverage.account()).isEqualTo(SAVINGS);
            assertThat(coverage.covered()).hasSize(1);
            assertThat(coverage.coveredUntil()).isEqualTo(LocalDate.of(2026, 1, 31));
        });
    }

    @Test
    void passesTheRejectedDocumentsThroughToTheReport() {
        DocumentOverview rejected = new DocumentOverview(FactIds.document(REJECTED_SHA), REJECTED_SHA,
                DocumentStatus.UNSUPPORTED, "statement.unsupported", Map.of());
        GetCoverageReportUseCase useCase = new GetCoverageReportUseCase(
                new FakeStatements(List.of()), new FakeDocuments(List.of(rejected)));

        CoverageReport report = useCase.getCoverageReport();

        assertThat(report.accounts()).isEmpty();
        assertThat(report.rejectedDocuments()).containsExactly(rejected);
    }
}
