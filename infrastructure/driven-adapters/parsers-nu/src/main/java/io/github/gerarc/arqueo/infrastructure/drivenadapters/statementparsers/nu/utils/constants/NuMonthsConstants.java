package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.NuMonths;

import java.util.Map;

/** Constants of {@link NuMonths}. */
public final class NuMonthsConstants {

    private NuMonthsConstants() {
    }

    // Month abbreviations printed in the Nu Colombia account statement (and the common "sept" spelling).
    public static final Map<String, Integer> MONTHS = Map.ofEntries(
            Map.entry("ENE", 1), Map.entry("FEB", 2), Map.entry("MAR", 3), Map.entry("ABR", 4),
            Map.entry("MAY", 5), Map.entry("JUN", 6), Map.entry("JUL", 7), Map.entry("AGO", 8),
            Map.entry("SEP", 9), Map.entry("SEPT", 9), Map.entry("OCT", 10), Map.entry("NOV", 11),
            Map.entry("DIC", 12));

    // Full month names, printed in the total debt line of the Nu Colombia credit card statement.
    public static final Map<String, Integer> FULL_NAMES = Map.ofEntries(
            Map.entry("ENERO", 1), Map.entry("FEBRERO", 2), Map.entry("MARZO", 3), Map.entry("ABRIL", 4),
            Map.entry("MAYO", 5), Map.entry("JUNIO", 6), Map.entry("JULIO", 7), Map.entry("AGOSTO", 8),
            Map.entry("SEPTIEMBRE", 9), Map.entry("OCTUBRE", 10), Map.entry("NOVIEMBRE", 11),
            Map.entry("DICIEMBRE", 12));
}
