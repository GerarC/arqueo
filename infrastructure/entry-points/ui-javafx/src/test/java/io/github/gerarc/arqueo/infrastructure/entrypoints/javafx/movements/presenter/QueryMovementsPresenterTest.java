package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.presenter;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.api.QueryMovementsServicePort;
import io.github.gerarc.arqueo.domain.movement.model.MovementDirection;
import io.github.gerarc.arqueo.domain.movement.model.MovementFilter;
import io.github.gerarc.arqueo.domain.movement.model.MovementList;
import io.github.gerarc.arqueo.domain.movement.model.MovementQuery;
import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.AccountRef;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.mapper.MovementRowMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel.FilterState;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel.MovementsVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class QueryMovementsPresenterTest {

    private static final UUID ACCOUNT = UUID.fromString("00000000-0000-4000-8000-000000000501");
    private static final UUID OTHER_ACCOUNT = UUID.fromString("00000000-0000-4000-8000-000000000502");

    private static final class FakeView implements View {
        int loadings;
        final List<MovementsVm> shown = new ArrayList<>();
        final List<ErrorVm> errors = new ArrayList<>();

        @Override
        public void showLoading() {
            loadings++;
        }

        @Override
        public void showMovements(MovementsVm movements) {
            shown.add(movements);
        }

        @Override
        public void showError(ErrorVm error) {
            errors.add(error);
        }
    }

    /** Records the queries and answers with an empty list, or fails when told to. */
    private static final class FakeService implements QueryMovementsServicePort {
        final List<MovementQuery> queries = new ArrayList<>();
        RuntimeException failure;
        /** 1-based number of the call that fails, counted in the order the calls run; 0 for none. */
        int failOnCall;
        boolean truncated;

        @Override
        public MovementList queryMovements(MovementQuery query) {
            queries.add(query);
            if (failure != null || failOnCall == queries.size()) {
                throw failure != null ? failure
                        : new DomainException("synthetic.movements.failure", java.util.Map.of());
            }
            return new MovementList(List.of(), truncated);
        }
    }

    private static MovementRowMapper mapper() {
        return new MovementRowMapper(new Messages(SupportedLanguage.ENGLISH), new DisplayFormats(Locale.US));
    }

    private static QueryMovementsPresenter presenter(FakeService service, FakeView view) {
        QueryMovementsPresenter presenter = new QueryMovementsPresenter(service, Runnable::run, Runnable::run);
        presenter.attach(view, mapper());
        return presenter;
    }

    private static MovementQuery lastQuery(FakeService service) {
        return service.queries.get(service.queries.size() - 1);
    }

    @Test
    void openingAYearQueriesTheWholeYearWithNoFilters() {
        FakeService service = new FakeService();
        FakeView view = new FakeView();

        presenter(service, view).open(2025, Optional.empty());

        assertThat(lastQuery(service)).isEqualTo(new MovementQuery(Optional.empty(),
                new DateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31)), MovementFilter.none()));
        assertThat(view.loadings).isEqualTo(1);
        assertThat(view.shown).hasSize(1);
        assertThat(view.shown.get(0).year()).isEqualTo(2025);
    }

    @Test
    void openingOneAccountQueriesOnlyThatAccount() {
        FakeService service = new FakeService();

        presenter(service, new FakeView()).open(2025, Optional.of(ACCOUNT));

        assertThat(lastQuery(service).accountId()).contains(ACCOUNT);
    }

    @Test
    void textIsStrippedAndSentAsTheTextFilter() {
        FakeService service = new FakeService();
        QueryMovementsPresenter presenter = presenter(service, new FakeView());
        presenter.open(2025, Optional.empty());

        presenter.setText("  Synthetic Shop  ");

        assertThat(lastQuery(service).filter().text()).contains("Synthetic Shop");
    }

    @Test
    void blankTextMeansNoTextFilter() {
        FakeService service = new FakeService();
        QueryMovementsPresenter presenter = presenter(service, new FakeView());
        presenter.open(2025, Optional.empty());
        presenter.setText("abc");

        presenter.setText("     ");

        assertThat(lastQuery(service).filter().text()).isEmpty();
        assertThat(presenter.state().text()).isEmpty();
    }

    @Test
    void nullTextMeansNoTextFilter() {
        FakeService service = new FakeService();
        QueryMovementsPresenter presenter = presenter(service, new FakeView());
        presenter.open(2025, Optional.empty());

        presenter.setText(null);

        assertThat(lastQuery(service).filter().text()).isEmpty();
    }

    @Test
    void directionIsSentAsTheDirectionFilter() {
        FakeService service = new FakeService();
        QueryMovementsPresenter presenter = presenter(service, new FakeView());
        presenter.open(2025, Optional.empty());

        presenter.setDirection(MovementDirection.OUTFLOWS);

        assertThat(lastQuery(service).filter().direction()).isEqualTo(MovementDirection.OUTFLOWS);
    }

    @Test
    void chosenDatesAreSentAsTheRange() {
        FakeService service = new FakeService();
        QueryMovementsPresenter presenter = presenter(service, new FakeView());
        presenter.open(2025, Optional.empty());

        presenter.setDateRange(Optional.of(LocalDate.of(2025, 3, 1)), Optional.of(LocalDate.of(2025, 4, 30)));

        assertThat(lastQuery(service).range()).isEqualTo(
                new DateRange(LocalDate.of(2025, 3, 1), LocalDate.of(2025, 4, 30)));
    }

    @Test
    void fromDateAfterToDateSwapsThemSoTheRangeIsStillValid() {
        FakeService service = new FakeService();
        QueryMovementsPresenter presenter = presenter(service, new FakeView());
        presenter.open(2025, Optional.empty());

        presenter.setDateRange(Optional.of(LocalDate.of(2025, 3, 1)), Optional.of(LocalDate.of(2025, 2, 1)));

        assertThat(lastQuery(service).range()).isEqualTo(
                new DateRange(LocalDate.of(2025, 2, 1), LocalDate.of(2025, 3, 1)));
    }

    @Test
    void datesBeforeTheYearAreClampedToItsFirstDay() {
        FakeService service = new FakeService();
        QueryMovementsPresenter presenter = presenter(service, new FakeView());
        presenter.open(2025, Optional.empty());

        presenter.setDateRange(Optional.of(LocalDate.of(2024, 6, 1)), Optional.empty());

        assertThat(lastQuery(service).range().from()).isEqualTo(LocalDate.of(2025, 1, 1));
    }

    @Test
    void datesAfterTheYearAreClampedToItsLastDay() {
        FakeService service = new FakeService();
        QueryMovementsPresenter presenter = presenter(service, new FakeView());
        presenter.open(2025, Optional.empty());

        presenter.setDateRange(Optional.empty(), Optional.of(LocalDate.of(2026, 2, 1)));

        assertThat(lastQuery(service).range().to()).isEqualTo(LocalDate.of(2025, 12, 31));
    }

    @Test
    void emptyDatesMeanTheWholeYear() {
        FakeService service = new FakeService();
        QueryMovementsPresenter presenter = presenter(service, new FakeView());
        presenter.open(2025, Optional.empty());
        presenter.setDateRange(Optional.of(LocalDate.of(2025, 5, 1)), Optional.of(LocalDate.of(2025, 5, 2)));

        presenter.setDateRange(Optional.empty(), Optional.empty());

        assertThat(lastQuery(service).range()).isEqualTo(
                new DateRange(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31)));
    }

    @Test
    void chosenAccountFilterIsSentWhenTheWindowShowsAllAccounts() {
        FakeService service = new FakeService();
        QueryMovementsPresenter presenter = presenter(service, new FakeView());
        presenter.open(2025, Optional.empty());

        presenter.setAccount(Optional.of(OTHER_ACCOUNT));

        assertThat(lastQuery(service).accountId()).contains(OTHER_ACCOUNT);
    }

    @Test
    void theAccountOfTheWindowWinsOverTheAccountFilter() {
        FakeService service = new FakeService();
        QueryMovementsPresenter presenter = presenter(service, new FakeView());
        presenter.open(2025, Optional.of(ACCOUNT));

        presenter.setAccount(Optional.of(OTHER_ACCOUNT));

        assertThat(lastQuery(service).accountId()).contains(ACCOUNT);
    }

    @Test
    void changingNothingDoesNotQueryAgain() {
        FakeService service = new FakeService();
        QueryMovementsPresenter presenter = presenter(service, new FakeView());
        presenter.open(2025, Optional.empty());

        presenter.setDirection(MovementDirection.ALL);
        presenter.setText("");
        presenter.setAccount(Optional.empty());

        assertThat(service.queries).hasSize(1);
    }

    @Test
    void refreshAsksAgainWithTheSameYearAndFilters() {
        FakeService service = new FakeService();
        QueryMovementsPresenter presenter = presenter(service, new FakeView());
        presenter.open(2025, Optional.empty());
        presenter.setText("rent");

        presenter.refresh();

        assertThat(service.queries).hasSize(3);
        assertThat(lastQuery(service).filter().text()).contains("rent");
    }

    @Test
    void stateReportsTheFiltersInForce() {
        FakeService service = new FakeService();
        QueryMovementsPresenter presenter = presenter(service, new FakeView());
        presenter.open(2025, Optional.empty());

        presenter.setText("rent");
        presenter.setDirection(MovementDirection.INFLOWS);

        assertThat(presenter.state()).isEqualTo(new FilterState("rent", MovementDirection.INFLOWS, Optional.empty(),
                Optional.empty(), Optional.empty()));
    }

    @Test
    void nothingIsQueriedBeforeAYearIsOpened() {
        FakeService service = new FakeService();
        QueryMovementsPresenter presenter = presenter(service, new FakeView());

        presenter.setText("rent");
        presenter.refresh();

        assertThat(service.queries).isEmpty();
    }

    @Test
    void truncatedFlagOfTheAnswerIsPassedToTheScreen() {
        FakeService service = new FakeService();
        service.truncated = true;
        FakeView view = new FakeView();

        presenter(service, view).open(2025, Optional.empty());

        assertThat(view.shown.get(0).truncated()).isTrue();
    }

    @Test
    void failureIsPushedAsAnErrorWithItsCode() {
        FakeService service = new FakeService();
        service.failure = new DomainException("synthetic.movements.failure", java.util.Map.of("limit", "5"));
        FakeView view = new FakeView();

        presenter(service, view).open(2025, Optional.empty());

        assertThat(view.shown).isEmpty();
        assertThat(view.errors).singleElement().satisfies(error -> {
            assertThat(error.code()).isEqualTo("synthetic.movements.failure");
            assertThat(error.params()).containsEntry("limit", "5");
        });
    }

    @Test
    void setAccountsShowsTheLastAnswerAgainWithTheNewNames() {
        FakeService service = new FakeService();
        FakeView view = new FakeView();
        QueryMovementsPresenter presenter = presenter(service, view);
        presenter.open(2025, Optional.empty());

        presenter.setAccounts(List.of(new AccountRef(ACCOUNT, "Holiday fund", "Holiday fund (x)")));

        assertThat(view.shown).hasSize(2);
        assertThat(view.shown.get(1).rows()).isEmpty();
    }

    @Test
    void attachingAgainShowsTheLastAnswerWithoutQueryingAgain() {
        FakeService service = new FakeService();
        QueryMovementsPresenter presenter = presenter(service, new FakeView());
        presenter.open(2025, Optional.empty());

        FakeView rebuilt = new FakeView();
        presenter.attach(rebuilt, mapper());

        assertThat(service.queries).hasSize(1);
        assertThat(rebuilt.shown).hasSize(1);
    }

    @Test
    void anAnswerForAnOlderFilterIsDroppedWhenANewerOneWasAsked() {
        FakeService service = new FakeService();
        FakeView view = new FakeView();
        Deque<Runnable> background = new ArrayDeque<>();
        QueryMovementsPresenter presenter = new QueryMovementsPresenter(service, background::add, Runnable::run);
        presenter.attach(view, mapper());
        presenter.open(2025, Optional.empty());
        presenter.setText("first");
        presenter.setText("second");

        // Three queries are waiting: the open, then "first", then "second". The newest runs first; the two older
        // answers arrive later and must not be shown.
        background.pollLast().run();
        background.pollFirst().run();
        background.pollFirst().run();

        assertThat(view.shown).hasSize(1);
        assertThat(service.queries).extracting(query -> query.filter().text().orElse(""))
                .contains("second", "first", "");
    }

    @Test
    void anErrorForAnOlderFilterIsDroppedWhenANewerOneWasAsked() {
        FakeService service = new FakeService();
        FakeView view = new FakeView();
        Deque<Runnable> background = new ArrayDeque<>();
        QueryMovementsPresenter presenter = new QueryMovementsPresenter(service, background::add, Runnable::run);
        presenter.attach(view, mapper());
        presenter.open(2025, Optional.empty());
        presenter.setText("late");
        // The first call to run (the open) fails; the second (the newer text) succeeds.
        service.failOnCall = 1;

        background.pollFirst().run();
        background.pollFirst().run();

        assertThat(view.errors).isEmpty();
        assertThat(view.shown).hasSize(1);
    }

    @Test
    void openingAnInstitutionQueriesTheWholeYearAndKeepsOnlyTheRowsOfItsAccounts() {
        String sha = "a".repeat(64);
        MovementView mine = new MovementView(UUID.fromString("00000000-0000-4000-8000-000000000601"), ACCOUNT,
                LocalDate.of(2025, 3, 1), Money.of("10.00", "COP"), "Synthetic one", Optional.empty(),
                List.of(new SourceRef(sha, 1, 1)));
        MovementView mineToo = new MovementView(UUID.fromString("00000000-0000-4000-8000-000000000602"), ACCOUNT,
                LocalDate.of(2025, 3, 2), Money.of("-4.00", "COP"), "Synthetic two", Optional.empty(),
                List.of(new SourceRef(sha, 1, 2)));
        MovementView theirs = new MovementView(UUID.fromString("00000000-0000-4000-8000-000000000603"),
                OTHER_ACCOUNT, LocalDate.of(2025, 3, 3), Money.of("7.00", "COP"), "Synthetic three",
                Optional.empty(), List.of(new SourceRef(sha, 1, 3)));
        List<MovementQuery> queries = new ArrayList<>();
        QueryMovementsServicePort service = query -> {
            queries.add(query);
            return new MovementList(List.of(mine, theirs, mineToo), true);
        };
        FakeView view = new FakeView();
        QueryMovementsPresenter presenter = new QueryMovementsPresenter(service, Runnable::run, Runnable::run);
        presenter.attach(view, mapper());

        presenter.openInstitution(2025, java.util.Set.of(ACCOUNT));

        assertThat(queries).hasSize(1);
        assertThat(queries.get(0).accountId()).isEmpty();
        assertThat(presenter.scope()).containsExactly(ACCOUNT);
        MovementsVm shown = view.shown.get(view.shown.size() - 1);
        assertThat(shown.rows()).extracting(row -> row.accountId()).containsOnly(ACCOUNT).hasSize(2);
        assertThat(shown.rowCountText()).isEqualTo(
                new Messages(SupportedLanguage.ENGLISH).get("movements.count", "2"));
        assertThat(shown.truncated()).isTrue();
    }

    @Test
    void openingAYearOrAnAccountAfterAnInstitutionClearsTheScope() {
        QueryMovementsPresenter presenter = presenter(new FakeService(), new FakeView());
        presenter.openInstitution(2025, java.util.Set.of(ACCOUNT));

        presenter.open(2025, Optional.empty());

        assertThat(presenter.scope()).isEmpty();
    }
}
