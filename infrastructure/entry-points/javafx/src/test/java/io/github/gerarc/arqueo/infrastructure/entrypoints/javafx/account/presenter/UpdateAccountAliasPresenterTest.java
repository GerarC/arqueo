package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.presenter;

import io.github.gerarc.arqueo.domain.account.api.UpdateAccountAliasServicePort;
import io.github.gerarc.arqueo.domain.account.exception.AccountNotFoundException;
import io.github.gerarc.arqueo.domain.account.exception.InvalidAliasException;
import io.github.gerarc.arqueo.domain.account.model.*;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.AccountSummary;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.account.model.UpdateAccountAliasCommand;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.mapper.AccountLabelMapper;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.model.UpdateAccountAliasPresenterView;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.AliasUpdatedVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.SupportedLanguage;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.viewmodel.ErrorVm;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class UpdateAccountAliasPresenterTest {

    private static final UUID ACCOUNT = UUID.fromString("00000000-0000-4000-8000-000000000201");
    private static final Account NU_ACCOUNT = Account.identify(new Institution("nu"), AccountKind.SAVINGS,
            "8000900010002222");

    private static final class FakeView implements UpdateAccountAliasPresenterView {
        final List<AliasUpdatedVm> updated = new ArrayList<>();
        final List<ErrorVm> failed = new ArrayList<>();

        @Override
        public void aliasUpdated(AliasUpdatedVm updatedVm) {
            updated.add(updatedVm);
        }

        @Override
        public void aliasFailed(ErrorVm error) {
            failed.add(error);
        }
    }

    /** Records the command it received and answers with the summary it was given, or throws the failure. */
    private static final class FakeService implements UpdateAccountAliasServicePort {
        final List<UpdateAccountAliasCommand> commands = new ArrayList<>();
        Optional<RuntimeException> failure = Optional.empty();

        @Override
        public AccountSummary updateAccountAlias(UpdateAccountAliasCommand command) {
            commands.add(command);
            failure.ifPresent(error -> {
                throw error;
            });
            return new AccountSummary(command.accountId(), NU_ACCOUNT, command.alias());
        }
    }

    private static AccountLabelMapper mapper(SupportedLanguage language) {
        Messages messages = new Messages(language);
        return new AccountLabelMapper(messages, new EnumLabels(messages));
    }

    private static UpdateAccountAliasPresenter presenter(FakeService service, FakeView view) {
        UpdateAccountAliasPresenter presenter = new UpdateAccountAliasPresenter(service, Runnable::run, Runnable::run);
        presenter.attach(view, mapper(SupportedLanguage.ENGLISH));
        return presenter;
    }

    @Test
    void renamingPushesTheNewLabelWithTheTrimmedAlias() {
        FakeService service = new FakeService();
        FakeView view = new FakeView();

        presenter(service, view).rename(ACCOUNT, "  Vacation fund  ");

        assertThat(service.commands).containsExactly(
                new UpdateAccountAliasCommand(ACCOUNT, Optional.of("Vacation fund")));
        assertThat(view.updated).containsExactly(new AliasUpdatedVm(ACCOUNT, "Vacation fund"));
        assertThat(view.failed).isEmpty();
    }

    @Test
    void blankTextRemovesTheAlias() {
        FakeService service = new FakeService();
        FakeView view = new FakeView();

        presenter(service, view).rename(ACCOUNT, "    ");

        assertThat(service.commands).containsExactly(new UpdateAccountAliasCommand(ACCOUNT, Optional.empty()));
        assertThat(view.updated).hasSize(1);
        assertThat(view.updated.get(0).label()).isEqualTo(new EnumLabelsFor(SupportedLanguage.ENGLISH).account());
    }

    @Test
    void nullTextAlsoRemovesTheAlias() {
        FakeService service = new FakeService();

        presenter(service, new FakeView()).rename(ACCOUNT, null);

        assertThat(service.commands).containsExactly(new UpdateAccountAliasCommand(ACCOUNT, Optional.empty()));
    }

    @Test
    void accountNotFoundBecomesAnErrorWithItsCodeAndParameters() {
        FakeService service = new FakeService();
        service.failure = Optional.of(new AccountNotFoundException(ACCOUNT));
        FakeView view = new FakeView();

        presenter(service, view).rename(ACCOUNT, "Anything");

        assertThat(view.updated).isEmpty();
        assertThat(view.failed).hasSize(1);
        assertThat(view.failed.get(0).code()).isEqualTo("account.notFound");
        assertThat(view.failed.get(0).params()).containsEntry("accountId", ACCOUNT.toString());
    }

    @Test
    void aliasThatIsTooLongBecomesAnErrorWithTheMaximumLength() {
        FakeService service = new FakeService();
        service.failure = Optional.of(InvalidAliasException.tooLong(40));
        FakeView view = new FakeView();

        presenter(service, view).rename(ACCOUNT, "x".repeat(41));

        assertThat(view.failed).extracting(ErrorVm::code).containsExactly("account.alias.tooLong");
        assertThat(view.failed.get(0).params()).containsEntry("max", "40");
    }

    @Test
    void invalidAliasBecomesAnErrorWithoutParameters() {
        FakeService service = new FakeService();
        service.failure = Optional.of(InvalidAliasException.invalid());
        FakeView view = new FakeView();

        presenter(service, view).rename(ACCOUNT, "bad\u0007name");

        assertThat(view.failed).hasSize(1);
        assertThat(view.failed.get(0).code()).isEqualTo("account.alias.invalid");
        assertThat(view.failed.get(0).params()).isEmpty();
    }

    @Test
    void unexpectedFailureBecomesTheUnexpectedCode() {
        FakeService service = new FakeService();
        service.failure = Optional.of(new IllegalStateException("synthetic"));
        FakeView view = new FakeView();

        presenter(service, view).rename(ACCOUNT, "Anything");

        assertThat(view.failed).extracting(ErrorVm::code).containsExactly("ui.unexpected");
    }

    /** The label of an account without alias, computed the same way the presenter does. */
    private record EnumLabelsFor(SupportedLanguage language) {
        String account() {
            Messages messages = new Messages(language);
            return new EnumLabels(messages).account(NU_ACCOUNT);
        }
    }
}
