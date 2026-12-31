package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.utils.constants;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.viewmodel.AccountRef;

/** Constants of {@link MovementsController}. */
public final class MovementsControllerConstants {

    private MovementsControllerConstants() {
    }

    /** Stands for "all accounts" in the account filter. */
    public static final AccountRef ALL_ACCOUNTS = new AccountRef(null, "", "");
    /** The least height the table keeps before the tab starts to scroll. */
    public static final double TABLE_MIN_HEIGHT = 320;
}
