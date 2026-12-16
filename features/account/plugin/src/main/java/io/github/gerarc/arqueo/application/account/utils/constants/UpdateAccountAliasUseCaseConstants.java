package io.github.gerarc.arqueo.application.account.utils.constants;

import io.github.gerarc.arqueo.application.account.usecase.UpdateAccountAliasUseCase;

/** Constants of {@link UpdateAccountAliasUseCase}. */
public final class UpdateAccountAliasUseCaseConstants {

    private UpdateAccountAliasUseCaseConstants() {
    }

    /** Longest accepted alias, in characters (code points). */
    public static final int MAX_ALIAS_LENGTH = 60;
}
