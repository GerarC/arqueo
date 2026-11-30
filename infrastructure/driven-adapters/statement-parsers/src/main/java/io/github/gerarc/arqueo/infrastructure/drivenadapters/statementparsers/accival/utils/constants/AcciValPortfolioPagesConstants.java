package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants;

import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioFigure;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.AcciYValPortfolioPages;

import java.time.format.DateTimeFormatter;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** Constants of {@link AcciYValPortfolioPages}. */
public final class AcciValPortfolioPagesConstants {

    private AcciValPortfolioPagesConstants() {
    }

    public static final Currency COP = AcciValFundPageConstants.COP;

    public static final Institution INSTITUTION = new Institution("accionesyvalores");

    // Literals printed in the unified statement; matched ignoring accents, case and spaces.
    public static final String KEY_TITLE = TextNormalizer.key("Extracto de Inversiones");

    public static final String KEY_TOTAL = TextNormalizer.key("Total Portafolio");

    public static final String KEY_AVAILABLE_CASH = TextNormalizer.key("Saldo Disponible");

    public static final String KEY_TRUST = TextNormalizer.key("Fideicomiso");

    public static final String KEY_DE = TextNormalizer.key("de");

    public static final Map<String, PortfolioFigure> FIGURE_LABELS = Map.ofEntries(
            Map.entry(TextNormalizer.key("Saldos en Efectivo"), PortfolioFigure.CASH),
            Map.entry(TextNormalizer.key("Renta Variable"), PortfolioFigure.EQUITY),
            Map.entry(TextNormalizer.key("Renta Fija"), PortfolioFigure.FIXED_INCOME),
            Map.entry(TextNormalizer.key("Repos Activos"), PortfolioFigure.ACTIVE_REPOS),
            Map.entry(TextNormalizer.key("Simultáneas Activas"), PortfolioFigure.ACTIVE_SIMULTANEOUS),
            Map.entry(TextNormalizer.key("Fondo de Inversión Colectiva"), PortfolioFigure.COLLECTIVE_FUNDS),
            Map.entry(TextNormalizer.key("Renta Variable - Repo y otras garantías"),
                    PortfolioFigure.EQUITY_COLLATERAL),
            Map.entry(TextNormalizer.key("Renta Fija - Simultáneas y otras garantías"),
                    PortfolioFigure.FIXED_INCOME_COLLATERAL),
            Map.entry(TextNormalizer.key("Total Activos"), PortfolioFigure.TOTAL_ASSETS),
            Map.entry(TextNormalizer.key("Repos Pasivos"), PortfolioFigure.PASSIVE_REPOS),
            Map.entry(TextNormalizer.key("Simultáneas Pasivas"), PortfolioFigure.PASSIVE_SIMULTANEOUS),
            Map.entry(TextNormalizer.key("Total Pasivos"), PortfolioFigure.TOTAL_LIABILITIES),
            Map.entry(TextNormalizer.key("Total Portafolio"), PortfolioFigure.TOTAL_PORTFOLIO));

    /** Figures with no sample holding a value: a non-zero one is refused rather than guessed. */
    public static final List<PortfolioFigure> UNSUPPORTED_WHEN_NOT_ZERO = List.of(PortfolioFigure.FIXED_INCOME,
            PortfolioFigure.ACTIVE_REPOS, PortfolioFigure.ACTIVE_SIMULTANEOUS, PortfolioFigure.EQUITY_COLLATERAL,
            PortfolioFigure.FIXED_INCOME_COLLATERAL, PortfolioFigure.PASSIVE_REPOS,
            PortfolioFigure.PASSIVE_SIMULTANEOUS);

    public static final String SUMMARY_FIELD_MISSING = "summaryFieldMissing";

    public static final String UNSUPPORTED_FIGURE = "unsupportedFigure";

    public static final String UNRECOGNIZED_SUMMARY_LINE = "unrecognizedSummaryLine";

    public static final String SUMMARY_NOT_FOUND = "summaryNotFound";

    public static final String KEY_FIELD = "field";

    public static final String PESOS = "$";

    public static final int VALUE_LINE_REACH = 3;

    public static final double SUMMARY_AMOUNT_MIN_X = 480.0;

    public static final double SECTION_AMOUNT_MIN_X = 700.0;

    public static final double SECTION_LABEL_MAX_X = 120.0;

    public static final double SECTION_LABEL_REGION_X = 400.0;

    // The first cell of a table row is centred in its column, so where its first word starts depends on the length of
    // the text: the row-start limits only have to stay left of the next column (dates start near 194, the cash
    // account cell is the widest and ends near 370).
    public static final double CASH_ROW_START_MAX_X = 300.0;

    public static final double EQUITY_ROW_START_MAX_X = 190.0;

    public static final double FUND_NAME_MIN_X = 190.0;

    public static final int CASH_AMOUNTS = 4;

    public static final int EQUITY_AMOUNTS = 3;

    public static final String LAST4_MASK = "****";

    public static final int LAST4 = 4;

    public static final Pattern MONEY = Pattern.compile("\\d{1,3}(\\.\\d{3})*,\\d{2}|\\d+,\\d{2}");

    public static final Pattern QUANTITY = Pattern.compile("\\d{1,3}(\\.\\d{3})*(,\\d+)?|\\d+(,\\d+)?");

    public static final Pattern CASH_ROW_START = Pattern.compile("(\\d+)-.*");

    public static final Pattern TRUST_NUMBER = Pattern.compile("\\d+-\\d+");

    public static final Pattern DAY = Pattern.compile("\\d{1,2}");

    public static final Pattern YEAR = Pattern.compile("\\d{4}");

    public static final Pattern ROW_DATE = Pattern.compile("\\d{1,2}/\\d{2}/\\d{4}");

    public static final DateTimeFormatter ROW_FORMAT = DateTimeFormatter.ofPattern("d/MM/uuuu");

    // Spanish month names printed in the date under the title.
    public static final Map<String, Integer> MONTHS = Map.ofEntries(
            Map.entry("ENERO", 1), Map.entry("FEBRERO", 2), Map.entry("MARZO", 3), Map.entry("ABRIL", 4),
            Map.entry("MAYO", 5), Map.entry("JUNIO", 6), Map.entry("JULIO", 7), Map.entry("AGOSTO", 8),
            Map.entry("SEPTIEMBRE", 9), Map.entry("OCTUBRE", 10), Map.entry("NOVIEMBRE", 11),
            Map.entry("DICIEMBRE", 12));
}
