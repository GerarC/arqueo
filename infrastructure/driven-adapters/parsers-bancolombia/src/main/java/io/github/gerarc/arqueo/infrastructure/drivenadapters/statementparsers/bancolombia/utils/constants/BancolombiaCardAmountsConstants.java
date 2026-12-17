package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.BancolombiaCardAmounts;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** Constants of {@link BancolombiaCardAmounts}. */
public final class BancolombiaCardAmountsConstants {

    private BancolombiaCardAmountsConstants() {
    }

    public static final Locale LOCALE = Locale.of("es", "CO");

    public static final String DOLLAR = "$";

    public static final String MINUS = "-";

    public static final Pattern INSTALLMENT_PATTERN = Pattern.compile("\\d{1,3}/\\d{1,3}");

    // Month abbreviations printed in the Bancolombia credit card statement (lowercase, with a dot on the end date).
    public static final Map<String, Integer> MONTHS = Map.ofEntries(
            Map.entry("ENE", 1), Map.entry("FEB", 2), Map.entry("MAR", 3), Map.entry("ABR", 4),
            Map.entry("MAY", 5), Map.entry("JUN", 6), Map.entry("JUL", 7), Map.entry("AGO", 8),
            Map.entry("SEP", 9), Map.entry("SEPT", 9), Map.entry("OCT", 10), Map.entry("NOV", 11),
            Map.entry("DIC", 12));
}
