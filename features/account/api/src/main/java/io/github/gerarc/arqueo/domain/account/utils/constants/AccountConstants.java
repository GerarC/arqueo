package io.github.gerarc.arqueo.domain.account.utils.constants;

import io.github.gerarc.arqueo.domain.account.model.Account;

import java.util.regex.Pattern;

/** Constants of {@link Account}. */
public final class AccountConstants {

    private AccountConstants() {
    }

    public static final Pattern LAST4 = Pattern.compile("[0-9A-Za-z]{1,4}");
    public static final Pattern CARD_LAST4 = Pattern.compile("[0-9]{4}");
    public static final Pattern SHA256_HEX = Pattern.compile("[0-9a-f]{64}");
}
