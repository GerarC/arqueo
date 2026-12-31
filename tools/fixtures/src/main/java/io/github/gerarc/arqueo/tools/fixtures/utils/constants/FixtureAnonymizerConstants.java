package io.github.gerarc.arqueo.tools.fixtures.utils.constants;

import java.util.regex.Pattern;

/** Constants of {@link FixtureAnonymizer}. */
public final class FixtureAnonymizerConstants {

    private FixtureAnonymizerConstants() {
    }

    public static final Pattern EMAIL = Pattern.compile("[\\w.+-]+@[\\w-]+\\.[\\w.-]*[\\w-]");

    public static final Pattern LONG_DIGITS = Pattern.compile("\\d{7,}");

    public static final Pattern COMPACT_DATE =
            Pattern.compile("(?:19|20)\\d{2}(?:0[1-9]|1[0-2])(?:0[1-9]|[12]\\d|3[01])");

    public static final String FAKE_EMAIL = "user@example.com";
}
