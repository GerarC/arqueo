package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.presenter;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.coverage.api.GetYearOverviewServicePort;
import io.github.gerarc.arqueo.domain.coverage.model.YearOverview;
import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.mapper.AccountLabelMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.CodeMessages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.mapper.YearOverviewMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel.YearOverviewVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.Test;

class GetYearOverviewPresenterTest {

    private static final Clock NOW = Clock.fixed(Instant.parse("2026-11-28T12:00:00Z"), ZoneOffset.UTC);

    private static final class FakeView implements View {
        int loadings;
        final List<YearOverviewVm> shown = new ArrayList<>();
        final List<ErrorVm> errors = new ArrayList<>();

        @Override
        public void showLoading() {
            loadings++;
        }

        @Override
        public void showYearOverview(YearOverviewVm overview) {
            shown.add(overview);
        }

        @Override
        public void showError(ErrorVm error) {
            errors.add(error);
        }
    }

    /** Answers with an empty overview for the requested year, or fails for the years listed in {@code failing}. */
    private static final class FakeService implements GetYearOverviewServicePort {
        final List<Integer> requested = new ArrayList<>();
        final List<Integer> failing = new ArrayList<>();

        @Override
        public YearOverview getYearOverview(int year) {
            requested.add(year);
            if (failing.contains(year)) {
                throw new DomainException("synthetic.year.failure", Map.of("year", Integer.toString(year)));
            }
            return new YearOverview(year, List.of(), List.of());
        }
    }

    private static YearOverviewMapper mapper(SupportedLanguage language) {
        Messages messages = new Messages(language);
        EnumLabels labels = new EnumLabels(messages);
        return new YearOverviewMapper(messages, new DisplayFormats(Locale.US), labels, new CodeMessages(messages),
                new AccountLabelMapper(messages, labels), NOW);
    }

    @Test
    void loadingShowsTheLoadingStateThenTheYearOverview() {
        FakeView view = new FakeView();
        FakeService service = new FakeService();
        GetYearOverviewPresenter presenter = new GetYearOverviewPresenter(service, Runnable::run, Runnable::run);
        presenter.attach(view, mapper(SupportedLanguage.ENGLISH));

        presenter.load(2025);

        assertThat(view.loadings).isEqualTo(1);
        assertThat(service.requested).containsExactly(2025);
        assertThat(view.shown).hasSize(1);
        assertThat(view.shown.get(0).year()).isEqualTo(2025);
        assertThat(view.errors).isEmpty();
    }

    @Test
    void loadingAnotherYearAsksTheServiceForThatYear() {
        FakeView view = new FakeView();
        FakeService service = new FakeService();
        GetYearOverviewPresenter presenter = new GetYearOverviewPresenter(service, Runnable::run, Runnable::run);
        presenter.attach(view, mapper(SupportedLanguage.ENGLISH));

        presenter.load(2024);
        presenter.load(2025);

        assertThat(service.requested).containsExactly(2024, 2025);
        assertThat(view.shown).extracting(YearOverviewVm::year).containsExactly(2024, 2025);
    }

    @Test
    void reloadAsksAgainForTheCurrentYear() {
        FakeView view = new FakeView();
        FakeService service = new FakeService();
        GetYearOverviewPresenter presenter = new GetYearOverviewPresenter(service, Runnable::run, Runnable::run);
        presenter.attach(view, mapper(SupportedLanguage.ENGLISH));
        presenter.load(2025);

        presenter.reload();

        assertThat(service.requested).containsExactly(2025, 2025);
        assertThat(view.shown).hasSize(2);
    }

    @Test
    void reloadBeforeAnyYearIsChosenDoesNothing() {
        FakeView view = new FakeView();
        FakeService service = new FakeService();
        GetYearOverviewPresenter presenter = new GetYearOverviewPresenter(service, Runnable::run, Runnable::run);
        presenter.attach(view, mapper(SupportedLanguage.ENGLISH));

        presenter.reload();

        assertThat(service.requested).isEmpty();
        assertThat(view.loadings).isZero();
    }

    @Test
    void domainErrorIsPushedAsAnErrorWithItsCodeAndParameters() {
        FakeView view = new FakeView();
        FakeService service = new FakeService();
        service.failing.add(2023);
        GetYearOverviewPresenter presenter = new GetYearOverviewPresenter(service, Runnable::run, Runnable::run);
        presenter.attach(view, mapper(SupportedLanguage.ENGLISH));

        presenter.load(2023);

        assertThat(view.shown).isEmpty();
        assertThat(view.errors).singleElement().satisfies(error -> {
            assertThat(error.code()).isEqualTo("synthetic.year.failure");
            assertThat(error.params()).containsEntry("year", "2023");
        });
    }

    @Test
    void attachingAgainShowsTheLastOverviewWithTheNewMapperWithoutAskingAgain() {
        FakeService service = new FakeService();
        GetYearOverviewPresenter presenter = new GetYearOverviewPresenter(service, Runnable::run, Runnable::run);
        presenter.attach(new FakeView(), mapper(SupportedLanguage.ENGLISH));
        presenter.load(2025);

        FakeView rebuilt = new FakeView();
        presenter.attach(rebuilt, mapper(SupportedLanguage.SPANISH));

        assertThat(service.requested).containsExactly(2025);
        assertThat(rebuilt.shown).hasSize(1);
        assertThat(rebuilt.shown.get(0).title()).isEqualTo(
                new Messages(SupportedLanguage.SPANISH).get("overview.year.title", "2025"));
    }

    @Test
    void anAnswerForAnOlderRequestIsDroppedWhenANewerOneWasAsked() {
        FakeView view = new FakeView();
        FakeService service = new FakeService();
        Deque<Runnable> background = new ArrayDeque<>();
        GetYearOverviewPresenter presenter = new GetYearOverviewPresenter(service, background::add, Runnable::run);
        presenter.attach(view, mapper(SupportedLanguage.ENGLISH));

        presenter.load(2024);
        presenter.load(2025);
        // The newer answer arrives first; the older one, asked before, must not replace it.
        background.pollLast().run();
        background.pollFirst().run();

        assertThat(view.shown).extracting(YearOverviewVm::year).containsExactly(2025);
    }

    @Test
    void anErrorForAnOlderRequestIsDroppedWhenANewerOneWasAsked() {
        FakeView view = new FakeView();
        FakeService service = new FakeService();
        service.failing.add(2024);
        Deque<Runnable> background = new ArrayDeque<>();
        GetYearOverviewPresenter presenter = new GetYearOverviewPresenter(service, background::add, Runnable::run);
        presenter.attach(view, mapper(SupportedLanguage.ENGLISH));

        presenter.load(2024);
        presenter.load(2025);
        background.pollFirst().run();
        background.pollFirst().run();

        assertThat(view.errors).isEmpty();
        assertThat(view.shown).extracting(YearOverviewVm::year).containsExactly(2025);
    }

    @Test
    void loadingAnInstitutionTitlesTheOverviewWithItAndKeepsItOnReload() {
        FakeView view = new FakeView();
        FakeService service = new FakeService();
        GetYearOverviewPresenter presenter = new GetYearOverviewPresenter(service, Runnable::run, Runnable::run);
        presenter.attach(view, mapper(SupportedLanguage.ENGLISH));

        presenter.load(2025, java.util.Optional.of("nu"));
        presenter.reload();

        Messages messages = new Messages(SupportedLanguage.ENGLISH);
        String expected = messages.get("overview.entity.title", "2025", new EnumLabels(messages).institution("nu"));
        assertThat(view.shown).extracting(YearOverviewVm::title).containsExactly(expected, expected);
        assertThat(service.requested).containsExactly(2025, 2025);
    }
}
