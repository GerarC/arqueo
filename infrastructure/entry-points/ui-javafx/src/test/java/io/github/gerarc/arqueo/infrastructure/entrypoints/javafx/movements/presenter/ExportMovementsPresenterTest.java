package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.presenter;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.export.model.TabularExport;
import io.github.gerarc.arqueo.domain.movement.model.MovementFilter;
import io.github.gerarc.arqueo.domain.movement.model.MovementList;
import io.github.gerarc.arqueo.domain.movement.model.MovementQuery;
import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.mapper.MovementExportMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.model.Result;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.presenter.QueryMovementsPresenter.ExportRequest;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Invented descriptions, amounts and document hashes only. */
class ExportMovementsPresenterTest {

    private static final UUID FIRST = UUID.fromString("00000000-0000-4000-8000-000000000a01");
    private static final UUID SECOND = UUID.fromString("00000000-0000-4000-8000-000000000a02");
    private static final Path TARGET = Path.of("synthetic-export.csv");
    private static final String SHA = "d".repeat(64);
    private static final Messages MESSAGES = new Messages(SupportedLanguage.ENGLISH);

    private static final class FakeExporter implements io.github.gerarc.arqueo.domain.export.api.ExportTableServicePort {
        final List<TabularExport> tables = new ArrayList<>();

        @Override
        public void exportTable(Path target, TabularExport table) {
            tables.add(table);
        }
    }

    private static final class FakeResult implements Result {
        final List<Integer> exported = new ArrayList<>();
        final List<ErrorVm> errors = new ArrayList<>();

        @Override
        public void exported(Path file, int rows) {
            exported.add(rows);
        }

        @Override
        public void failed(ErrorVm error) {
            errors.add(error);
        }
    }

    private static MovementView movement(UUID account, String description) {
        return new MovementView(UUID.randomUUID(), account, LocalDate.of(2025, 4, 2), Money.of("-30.00", "COP"),
                description, Optional.empty(), List.of(new SourceRef(SHA, 1, 3)));
    }

    private static ExportRequest request(Set<UUID> scope) {
        return new ExportRequest(new MovementQuery(Optional.empty(),
                new DateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31)), MovementFilter.none()), scope);
    }

    private static MovementExportMapper mapper() {
        return new MovementExportMapper(MESSAGES, new EnumLabels(MESSAGES), id -> "Synthetic account " + id.toString().substring(35));
    }

    @Test
    void writesTheTableBuiltFromTheMovementsAndReportsTheRowCount() {
        ListingService listing = new ListingService(new MovementList(List.of(
                movement(FIRST, "Synthetic shop"), movement(SECOND, "Synthetic bakery")), false));
        FakeExporter exporter = new FakeExporter();
        FakeResult result = new FakeResult();

        new ExportMovementsPresenter(listing, exporter, Runnable::run, Runnable::run)
                .export(request(Set.of()), TARGET, mapper(), result);

        assertThat(exporter.tables).hasSize(1);
        assertThat(exporter.tables.get(0).headers()).hasSize(11);
        assertThat(exporter.tables.get(0).rows()).hasSize(2);
        assertThat(exporter.tables.get(0).rows().get(0).get(2)).isEqualTo("Synthetic shop");
        assertThat(result.exported).containsExactly(2);
        assertThat(result.errors).isEmpty();
    }

    @Test
    void limitsTheExportToTheAccountsOfTheScope() {
        ListingService listing = new ListingService(new MovementList(List.of(
                movement(FIRST, "Synthetic shop"), movement(SECOND, "Synthetic bakery")), false));
        FakeExporter exporter = new FakeExporter();
        FakeResult result = new FakeResult();

        new ExportMovementsPresenter(listing, exporter, Runnable::run, Runnable::run)
                .export(request(Set.of(SECOND)), TARGET, mapper(), result);

        assertThat(exporter.tables.get(0).rows()).hasSize(1);
        assertThat(exporter.tables.get(0).rows().get(0).get(2)).isEqualTo("Synthetic bakery");
        assertThat(result.exported).containsExactly(1);
    }

    @Test
    void aFailureIsReportedAsAnErrorAndNothingIsWritten() {
        ListingService listing = new ListingService(null);
        listing.failure = new DomainException("synthetic.export.failure", java.util.Map.of());
        FakeExporter exporter = new FakeExporter();
        FakeResult result = new FakeResult();

        new ExportMovementsPresenter(listing, exporter, Runnable::run, Runnable::run)
                .export(request(Set.of()), TARGET, mapper(), result);

        assertThat(exporter.tables).isEmpty();
        assertThat(result.exported).isEmpty();
        assertThat(result.errors).singleElement()
                .satisfies(error -> assertThat(error.code()).isEqualTo("synthetic.export.failure"));
    }

    /** Answers with the given list, or fails when a failure is set. */
    private static final class ListingService implements io.github.gerarc.arqueo.domain.movement.api.ListAllMovementsServicePort {
        private final MovementList answer;
        RuntimeException failure;

        ListingService(MovementList answer) {
            this.answer = answer;
        }

        @Override
        public MovementList listAllMovements(MovementQuery query) {
            if (failure != null) {
                throw failure;
            }
            return answer;
        }
    }
}
