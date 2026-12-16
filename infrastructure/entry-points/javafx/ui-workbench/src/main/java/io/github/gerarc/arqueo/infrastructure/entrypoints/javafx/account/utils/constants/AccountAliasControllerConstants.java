package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.utils.constants;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller.AccountAliasController;

/** Constants of {@link AccountAliasController}. */
public final class AccountAliasControllerConstants {

    private AccountAliasControllerConstants() {
    }

    /** Same limit the use case enforces; the dialog stops typing at it so the error is rarely seen. */
    public static final int MAX_ALIAS_LENGTH = 60;
}
