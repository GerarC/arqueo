package io.github.gerarc.arqueo.domain.account.model;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Identifies one of the user's accounts without keeping its full number, which is personal data.
 *
 * @param institution the institution that holds the account
 * @param kind        the kind of product
 * @param last4       the last digits of the account number (up to four), for display
 * @param numberHash  lowercase hex SHA-256 of {@code institutionCode:fullNumber}; distinguishes accounts
 *                    that end in the same digits (see ADR 0015 for its limits)
 */
public record Account(Institution institution, AccountKind kind, String last4, String numberHash) {

    private static final Pattern LAST4 = Pattern.compile("[0-9A-Za-z]{1,4}");
    private static final Pattern SHA256_HEX = Pattern.compile("[0-9a-f]{64}");

    public Account {
        Objects.requireNonNull(institution, "institution");
        Objects.requireNonNull(kind, "kind");
        if (last4 == null || !LAST4.matcher(last4).matches()) {
            throw new IllegalArgumentException("last4 must have 1 to 4 letters or digits");
        }
        if (numberHash == null || !SHA256_HEX.matcher(numberHash).matches()) {
            throw new IllegalArgumentException("numberHash must be a lowercase hex SHA-256");
        }
    }
}
