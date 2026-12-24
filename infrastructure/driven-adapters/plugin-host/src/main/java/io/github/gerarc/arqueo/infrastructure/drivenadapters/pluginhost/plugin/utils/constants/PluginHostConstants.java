package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants;

import java.util.Set;
import java.util.Map;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.TermType;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ProductKind;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.FigureKind;

/** Constants of the plugins folder adapter. */
public final class PluginHostConstants {

    private PluginHostConstants() {
    }

    /** Suffix of the files that are looked at in the plugins folder. */
    public static final String JAR_SUFFIX = ".jar";

    /** Name prefix of the private copy of a plugin JAR that actually runs. */
    public static final String PRIVATE_COPY_PREFIX = "arqueo-plugin-";

    /** File, inside the plugins folder, that lists the approved plugin hashes. */
    public static final String APPROVAL_FILE_NAME = "approved-plugins.txt";

    /** Separates the hash from the file name on a line of the approval file. */
    public static final char APPROVAL_SEPARATOR = '\t';

    /** Length of a SHA-256 in hex. */
    public static final int SHA256_HEX_LENGTH = 64;

    /** Folder, next to the plugins folder, that belongs to Arqueo: one folder per plugin id inside. */
    public static final String DATA_FOLDER = "plugin-data";

    /** The settings file of a plugin inside its data folder. */
    public static final String SETTINGS_FILE = "settings.properties";

    /** The manifest of a plugin, in its folder. */
    public static final String MANIFEST_FILE = "plugin.json";

    /** Reason code of a plugin cut off after its callbacks failed several times in a row. */
    public static final String CUT_OFF_FAILURES = "plugin.cutOffFailures";
    /** Reason code of a plugin cut off after its callbacks ran past their time limit several times in a row. */
    public static final String CUT_OFF_TIMEOUT = "plugin.cutOffTimeout";

    /**
     * The fields {@code plugin.json} may hold (see {@code documentation/plugins/plugin.schema.json}). Any other makes
     * the plugin fail to load, so a misspelled field (a scope that is silently not granted) is never ignored.
     */
    public static final java.util.Set<String> MANIFEST_FIELDS = java.util.Set.of("id", "name", "version", "class", "api",
            "permissions", "scopes", "isolation", "requires", "optional");

    /** What a plugin id looks like (also the name of its folder). */
    public static final String ID_PATTERN = "[a-z0-9][a-z0-9-]{1,48}[a-z0-9]";

    /** How long a callback of a plugin may take before it counts as a failure, in seconds. */
    public static final long CALLBACK_TIMEOUT_SECONDS = 5;

    /** How long an isolated plugin has to start and register. */
    public static final long ISOLATED_START_TIMEOUT_SECONDS = 20;

    /** The heap an isolated plugin may use. */
    public static final String ISOLATED_MAX_HEAP = "-Xmx256m";

    /** Consecutive failed callbacks after which a plugin gets nothing more from the application. */
    public static final int MAX_CONSECUTIVE_FAILURES = 3;

    /** Separates the permissions in the manifest. */
    public static final String PERMISSION_SEPARATOR = ",";

    /** Joins the kind and the id of a contribution in the list shown to the user. */
    public static final String CONTRIBUTION_SEPARATOR = ":";

    /** Packages of the application a plugin can see: the contract and JavaFX (the platform comes from the parent). */
    public static final java.util.List<String> VISIBLE_PACKAGES =
            java.util.List.of("io.github.gerarc.arqueo.pluginapi.", "javafx.");

    /** Codes of the errors raised for a parser a plugin contributed. */
    public static final String PARSE_PLUGIN_FORMAT = "pluginFormat";
    public static final String PARSE_PLUGIN_FAILURE = "pluginFailure";
    public static final String PARSE_PLUGIN_NO_STATEMENTS = "pluginNoStatements";
    public static final String PARSE_INVALID_STATEMENT = "pluginInvalidStatement";

    /** The figures a plugin statement of each product may carry (ADR 0036). */
    public static final Map<ProductKind, Set<FigureKind>> FIGURES = Map.of(
            ProductKind.SAVINGS, Set.of(FigureKind.INTEREST_EARNED, FigureKind.AVERAGE_BALANCE,
                    FigureKind.FEE_CHARGED, FigureKind.TAX),
            ProductKind.CREDIT_CARD, Set.of(FigureKind.INTEREST_CHARGED, FigureKind.FEE_CHARGED,
                    FigureKind.CREDIT_LIMIT, FigureKind.CREDIT_AVAILABLE, FigureKind.MINIMUM_PAYMENT,
                    FigureKind.TOTAL_PAYMENT),
            ProductKind.INVESTMENT_FUND, Set.of(FigureKind.INVESTMENT_RETURN, FigureKind.TAX));

    /** The one date or rate of each product. */
    public static final Map<ProductKind, TermType> TERMS = Map.of(ProductKind.SAVINGS, TermType.ACCOUNT_RATE,
            ProductKind.CREDIT_CARD, TermType.DUE_DATE, ProductKind.INVESTMENT_FUND, TermType.FUND_RETURN);

    /** Figures that take money from the user: never positive. */
    public static final Set<FigureKind> CHARGES = Set.of(FigureKind.INTEREST_CHARGED, FigureKind.FEE_CHARGED,
            FigureKind.TAX);

    /** Plain amounts: never negative. */
    public static final Set<FigureKind> MAGNITUDES = Set.of(FigureKind.INTEREST_EARNED, FigureKind.CREDIT_LIMIT,
            FigureKind.MINIMUM_PAYMENT, FigureKind.TOTAL_PAYMENT);
}
