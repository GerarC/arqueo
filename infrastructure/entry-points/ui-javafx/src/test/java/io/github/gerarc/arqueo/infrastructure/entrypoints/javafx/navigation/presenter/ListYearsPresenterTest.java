package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.presenter;

import io.github.gerarc.arqueo.domain.account.exception.AccountNotFoundException;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.coverage.api.ListYearsServicePort;
import io.github.gerarc.arqueo.domain.coverage.model.YearEntry;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.mapper.AccountLabelMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.mapper.NavigationMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.View;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel.NavigationVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class ListYearsPresenterTest {

    private static final UUID ACCOUNT = UUID.fromString("00000000-0000-4000-8000-000000000101");

    /** Records what the presenter showed. */
    private static final class FakeView implements View {
        final List<NavigationVm> navigations = new ArrayList<>();
        final List<ErrorVm> errors = new ArrayList<>();

        @Override
        public void showNavigation(NavigationVm navigation) {
            navigations.add(navigation);
        }

        @Override
        public void showError(ErrorVm error) {
            errors.add(error);
        }
    }

    /** A service that answers with the given entries, or throws the given error, and counts its calls. */
    private static final class FakeService implements ListYearsServicePort {
        final AtomicInteger calls = new AtomicInteger();
        List<YearEntry> entries = List.of();
        RuntimeException failure;

        @Override
        public List<YearEntry> listYears() {
            calls.incrementAndGet();
            if (failure != null) {
                throw failure;
            }
            return entries;
        }
    }

    private static NavigationMapper mapper(SupportedLanguage language) {
        Messages messages = new Messages(language);
        EnumLabels labels = new EnumLabels(messages);
        return new NavigationMapper(messages, labels, new AccountLabelMapper(messages, labels));
    }

    private static List<YearEntry> oneAccountIn2025() {
        Account account = Account.identify(new Institution("bancolombia"), AccountKind.SAVINGS, "3000400050006666");
        return List.of(new YearEntry(2025, List.of(new AccountSummary(ACCOUNT, account, Optional.of("Trip")))));
    }

    @Test
    void loadShowsTheNavigationBuiltFromTheAnswer() {
        FakeService service = new FakeService();
        service.entries = oneAccountIn2025();
        FakeView view = new FakeView();
        ListYearsPresenter presenter = new ListYearsPresenter(service, Runnable::run, Runnable::run);
        presenter.attach(view, mapper(SupportedLanguage.ENGLISH));

        presenter.load();

        assertThat(view.navigations).hasSize(1);
        assertThat(view.navigations.get(0).years().get(0).year().year()).isEqualTo(2025);
        assertThat(view.navigations.get(0).years().get(0).accounts().get(0).label()).isEqualTo("Trip");
        assertThat(view.errors).isEmpty();
    }

    @Test
    void domainErrorIsPushedAsAnErrorWithItsCodeAndParameters() {
        FakeService service = new FakeService();
        service.failure = new AccountNotFoundException(ACCOUNT);
        FakeView view = new FakeView();
        ListYearsPresenter presenter = new ListYearsPresenter(service, Runnable::run, Runnable::run);
        presenter.attach(view, mapper(SupportedLanguage.ENGLISH));

        presenter.load();

        assertThat(view.navigations).isEmpty();
        assertThat(view.errors).hasSize(1);
        assertThat(view.errors.get(0).code()).isEqualTo("account.notFound");
        assertThat(view.errors.get(0).params()).containsEntry("accountId", ACCOUNT.toString());
    }

    @Test
    void unexpectedFailureIsPushedAsTheUnexpectedCode() {
        FakeService service = new FakeService();
        service.failure = new IllegalStateException("synthetic failure");
        FakeView view = new FakeView();
        ListYearsPresenter presenter = new ListYearsPresenter(service, Runnable::run, Runnable::run);
        presenter.attach(view, mapper(SupportedLanguage.ENGLISH));

        presenter.load();

        assertThat(view.errors).extracting(ErrorVm::code).containsExactly("ui.unexpected");
    }

    @Test
    void attachingAgainAfterALanguageChangeShowsTheLastAnswerWithTheNewMapperWithoutQueryingAgain() {
        FakeService service = new FakeService();
        service.entries = oneAccountIn2025();
        ListYearsPresenter presenter = new ListYearsPresenter(service, Runnable::run, Runnable::run);
        presenter.attach(new FakeView(), mapper(SupportedLanguage.ENGLISH));
        presenter.load();

        FakeView rebuilt = new FakeView();
        presenter.attach(rebuilt, mapper(SupportedLanguage.SPANISH));

        assertThat(service.calls.get()).isEqualTo(1);
        assertThat(rebuilt.navigations).hasSize(1);
        assertThat(rebuilt.navigations.get(0).years().get(0).year().year()).isEqualTo(2025);
    }

    @Test
    void attachingBeforeAnyAnswerShowsNothing() {
        FakeView view = new FakeView();
        ListYearsPresenter presenter = new ListYearsPresenter(new FakeService(), Runnable::run, Runnable::run);

        presenter.attach(view, mapper(SupportedLanguage.ENGLISH));

        assertThat(view.navigations).isEmpty();
        assertThat(view.errors).isEmpty();
    }

    @Test
    void theWorkRunsOnTheBackgroundExecutorAndTheResultOnTheUiExecutor() {
        FakeService service = new FakeService();
        service.entries = oneAccountIn2025();
        List<Runnable> background = new ArrayList<>();
        List<Runnable> ui = new ArrayList<>();
        FakeView view = new FakeView();
        ListYearsPresenter presenter = new ListYearsPresenter(service, background::add, ui::add);
        presenter.attach(view, mapper(SupportedLanguage.ENGLISH));

        presenter.load();

        assertThat(service.calls.get()).isZero();
        background.forEach(Runnable::run);
        assertThat(service.calls.get()).isEqualTo(1);
        assertThat(view.navigations).isEmpty();
        ui.forEach(Runnable::run);
        assertThat(view.navigations).hasSize(1);
    }
}
