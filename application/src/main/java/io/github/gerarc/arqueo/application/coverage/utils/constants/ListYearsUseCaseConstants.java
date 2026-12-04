package io.github.gerarc.arqueo.application.coverage.utils.constants;

import io.github.gerarc.arqueo.application.coverage.usecase.ListYearsUseCase;
import io.github.gerarc.arqueo.domain.account.model.Account;

import java.util.Comparator;

/** Constants of {@link ListYearsUseCase}. */
public final class ListYearsUseCaseConstants {

    private ListYearsUseCaseConstants() {
    }

    public static final Comparator<Account> BY_ACCOUNT = Comparator
            .comparing((Account a) -> a.institution().code())
            .thenComparing(a -> a.kind().name())
            .thenComparing(Account::last4)
            .thenComparing(Account::numberHash);
}
