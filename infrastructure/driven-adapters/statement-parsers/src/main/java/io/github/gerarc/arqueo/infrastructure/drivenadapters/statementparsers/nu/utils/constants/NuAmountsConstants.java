package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.NuAmounts;

import java.util.Locale;
import java.util.regex.Pattern;

/** Constants of {@link NuAmounts}. */
public final class NuAmountsConstants {

    private NuAmountsConstants() {
    }

    public static final Locale LOCALE = Locale.of("es", "CO");

    public static final Pattern FORMAT = Pattern.compile("([+-])?\\$(.+)");
}
