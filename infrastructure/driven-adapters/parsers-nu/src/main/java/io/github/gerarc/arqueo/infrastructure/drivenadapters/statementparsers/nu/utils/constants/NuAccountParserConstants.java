package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.statement.model.ParserFormat;
import java.util.Collections;
import java.util.Set;
import java.util.Map;
import java.util.LinkedHashMap;
import io.github.gerarc.arqueo.domain.shared.model.FactSign;
import io.github.gerarc.arqueo.domain.shared.model.FactMapping;
import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.parser.NuAccountParser;

import java.util.Currency;
import java.util.regex.Pattern;

/** Constants of {@link NuAccountParser}. */
public final class NuAccountParserConstants {

    private NuAccountParserConstants() {
    }

    /** "Rendimientos | 9,25% Efectivo Anual", under the balance of the account. */
    public static final Pattern ACCOUNT_RATE_LINE =
            Pattern.compile("Rendimientos \\| (\\d+(?:[.,]\\d+)?)% Efectivo Anual");
    /** "... haz crecer tu dinero al 9,25% Efectivo Anual", the rate of the pockets ("cajitas"). */
    public static final Pattern POCKET_RATE_LINE =
            Pattern.compile("dinero al (\\d+(?:[.,]\\d+)?)% Efectivo Anual");
    public static final String POCKET_DETAIL = "pockets";

    public static final String ID = "nu-account";

    public static final Institution INSTITUTION = new Institution("nu");

    public static final Currency COP = Currency.getInstance("COP");

    public static final Pattern DAY = Pattern.compile("\\d{1,2}");

    public static final Pattern YEAR = Pattern.compile("\\d{4}");

    public static final Pattern DIGITS = Pattern.compile("\\d+");

    public static final Pattern PAGE_COUNTER = Pattern.compile("\\d+/\\d+");

    // Literals printed in the Nu Colombia savings account statement; matched ignoring accents, case and spaces.
    public static final String COMPANY = "Nu Colombia Compañía de Financiamiento";

    public static final String SUMMARY_TITLE = "Resumen de tus movimientos";

    public static final String OPENING_LABEL = "Tu dinero al inicio del mes";

    public static final String CREDITS_LABEL = "Lo que entró a tu cuenta";

    public static final String DEBITS_LABEL = "Lo que salió de tu cuenta";

    public static final String TAX_LABEL = "Impuesto del 4x1000";

    public static final String COSTS_LABEL = "Costos por retiro";

    public static final String INTEREST_LABEL = "Rendimiento total de tu cuenta";

    public static final String CLOSING_LABEL = "Tu dinero a final del mes";

    public static final String ACCOUNT_NUMBER_LABEL = "Número de Cuenta";

    public static final String PERIOD_LABEL = "Período";

    public static final String MOVEMENTS_TITLE = "Movimientos";

    public static final String INTEREST_NOTE = "Los rendimientos se pagan a diario";

    public static final String FOOTER_START = "Nu Financiera";

    /** Id of the parser for the layout Nu used before the summary box was renamed (statements of 2024). */
    public static final String LEGACY_ID = "nu-account-legacy";

    /** Credits label of the older layout. Source: the 2024 Nu account statement summary box. */
    public static final String LEGACY_CREDITS_LABEL = "Depósitos que hiciste";

    /** Debits label of the older layout. Source: the 2024 Nu account statement summary box. */
    public static final String LEGACY_DEBITS_LABEL = "Pagos y retiros en el mes";

    /**
     * Customer-service heading that closes the movements of a month with no yield note (the older layout and months
     * without movements). Source: the Nu account statement.
     */
    public static final String MOVEMENTS_END_HEADING = "¿Tienes preguntas sobre tu extracto?";

    public static final String KEY_COMPANY = TextNormalizer.key(COMPANY);

    public static final String KEY_SUMMARY_TITLE = TextNormalizer.key(SUMMARY_TITLE);

    public static final String KEY_OPENING = TextNormalizer.key(OPENING_LABEL);

    public static final String KEY_TAX = TextNormalizer.key(TAX_LABEL);

    public static final String KEY_INTEREST = TextNormalizer.key(INTEREST_LABEL);

    public static final String KEY_MOVEMENTS_TITLE = TextNormalizer.key(MOVEMENTS_TITLE);

    public static final String KEY_NO_MOVEMENTS =
            TextNormalizer.key("No hiciste movimientos con tu Cuenta Nu este mes");

    public static final String KEY_INTEREST_NOTE = TextNormalizer.key(INTEREST_NOTE);

    public static final String KEY_FOOTER_START = TextNormalizer.key(FOOTER_START);

    public static final String KEY_ACCOUNT_NUMBER = TextNormalizer.key(ACCOUNT_NUMBER_LABEL);

    public static final String KEY_PERIOD = TextNormalizer.key(PERIOD_LABEL);

    /** Words from this x belong to the right-hand block (the summary box) on the first page. */
    public static final double SUMMARY_RIGHT_BLOCK_X = 290.0;

    /** A day is printed to the left of this x, the month abbreviation to the left of {@link #MONTH_X_MAX}. */
    public static final double DAY_X_MAX = 75.0;

    public static final double MONTH_X_MAX = 110.0;

    /** Descriptions start at this x or to its right. */
    public static final double DESCRIPTION_X_MIN = 115.0;

    /** Amounts are right-aligned: their right edge is at least this far to the right. */
    public static final double AMOUNT_RIGHT_MIN = 480.0;

    /** How far to the left of a label a value in its column may start. */
    public static final double COLUMN_MARGIN = 8.0;

    /** How this format's figures translate to the common vocabulary. */
    public static final Map<String, FactMapping> FACTS = facts();

    /** Figures read only for the statement's own checks. */
    public static final Set<String> WITHOUT_FACT = Set.of();

    private static Map<String, FactMapping> facts() {
        Map<String, FactMapping> facts = new LinkedHashMap<>();
        facts.put(INTEREST_LABEL, new FactMapping(FactKind.INTEREST_EARNED, FactSign.AS_PRINTED, ""));
        facts.put(TAX_LABEL, new FactMapping(FactKind.TAX, FactSign.NEGATED, "financial-transaction"));
        facts.put(COSTS_LABEL, new FactMapping(FactKind.FEE_CHARGED, FactSign.NEGATED, "withdrawal"));
        return Collections.unmodifiableMap(facts);
    }

    /** What this parser reads; the brand name is shown as it is in every language. */
    public static final ParserFormat FORMAT = new ParserFormat(INSTITUTION, "Nu", "Nu", AccountKind.SAVINGS);
}
