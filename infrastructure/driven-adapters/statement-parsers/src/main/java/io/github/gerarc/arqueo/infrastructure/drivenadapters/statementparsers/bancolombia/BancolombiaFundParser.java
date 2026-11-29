package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.utils.DocumentLines;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedDecimal;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException.Check;
import io.github.gerarc.arqueo.domain.statement.model.FundFigure;
import io.github.gerarc.arqueo.domain.statement.model.FundStatement;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.BancolombiaFundRows.Kind;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.BancolombiaFundRows.Row;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DateTimeException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Strategy for the monthly statement of a Bancolombia (Fiduciaria) investment fund: one page, one fund, in pesos. The
 * investor holds units and the balance is units times the unit value; units and the unit value print eight decimals.
 *
 * <p>The left block of the page (holder, address, advisor) is never read. The investment number of the right-hand
 * header identifies the account (ADR 0015) and is never kept. Movement amounts are unsigned: deposits (ADICION,
 * APERTURA) are positive, withdrawals (RETIRO) and the withholding (RETEFTE, paid by redeeming units) negative. When
 * the period yielded something, one synthetic INTEREST movement dated at the end of the period carries the net yield,
 * so the movements add up to the change of balance.
 *
 * <p>Reconciliation is mandatory: the balance equation, the three movement totals, the units (within one unit of the
 * eighth decimal per row) and units times unit value must match or the whole document fails.
 */
public final class BancolombiaFundParser implements StatementParser {

    public static final String ID = "bancolombia-fund";

    private static final Institution INSTITUTION = new Institution("bancolombia");

    /** Description of the movement generated from the net yield; it is not printed in the document. */
    static final String NET_YIELD_DESCRIPTION = "NET YIELD";

    // Literals printed in the Bancolombia investment fund statement; matched ignoring accents, case and spaces.
    private static final List<String> DETECTION_KEYS = List.of("Valor Unidad al Final", "SALDO ANTERIOR",
            "NUEVO SALDO", "Cuenta de Inversión", "EXTRACTO MENSUAL").stream().map(TextNormalizer::key).toList();
    private static final List<String> ACCOUNT_LABEL = keys("Cuenta", "de", "Inversión:");
    private static final String FROM_LABEL = TextNormalizer.key("Desde:");
    private static final String TO_LABEL = TextNormalizer.key("Hasta:");
    private static final List<String> UNIT_VALUE_LABEL = keys("Valor", "Unidad", "al", "Final:");
    private static final List<String> RETURN_LABEL = keys("Rentabilidad", "Periodo:");
    private static final String FEE_LINE = TextNormalizer.key("SOBRE VALOR DE LA CARTERA");
    private static final List<String> BAND_ONE = keys("SALDO ANTERIOR", "ADICIONES", "RETIROS");
    private static final List<String> BAND_TWO = keys("REND. NETOS", "RETENCION", "NUEVO SALDO");

    /** The holder's name, address and advisor are at the left; the page header values start at this x. */
    private static final double HEADER_MIN_X = 320.0;
    private static final int BAND_NUMBERS = 4;
    private static final BigDecimal UNIT_TOLERANCE = new BigDecimal("0.00000001");
    private static final int PESOS_SCALE = 2;

    private static final Pattern DIGITS = Pattern.compile("\\d+");

    @Override
    public String id() {
        return ID;
    }

    @Override
    public boolean supports(ExtractedDocument document) {
        List<String> missing = new ArrayList<>(DETECTION_KEYS);
        for (NumberedLine line : DocumentLines.of(document)) {
            String key = DocumentLines.key(line.text());
            missing.removeIf(key::contains);
        }
        return missing.isEmpty();
    }

    @Override
    public List<Statement> parse(ExtractedDocument document) {
        if (document.pages().size() > 1) {
            throw new StatementParseException("multiplePages", 0, 0);
        }
        String sha = document.sha256();
        List<NumberedLine> lines = DocumentLines.of(document);

        StatementPeriod period = readPeriod(lines);
        Account account = readAccount(lines);
        SourcedDecimal unitValue = labelled(lines, UNIT_VALUE_LABEL, "unitValue", sha);
        SourcedDecimal netReturn = labelled(lines, RETURN_LABEL, "netReturnPercent", sha);
        SourcedDecimal annualFee = readAnnualFee(lines, sha);
        Summary summary = readSummary(lines, sha);
        List<Row> rows = BancolombiaFundRows.read(lines, period, sha);

        reconcile(summary, unitValue, rows);
        return List.of(statement(sha, account, period, summary, unitValue, netReturn, annualFee, rows));
    }

    // ---------------------------------------------------------------- header

    private static StatementPeriod readPeriod(List<NumberedLine> lines) {
        for (NumberedLine line : lines) {
            List<TextWord> words = line.text().words();
            int from = indexOf(words, List.of(FROM_LABEL));
            int to = indexOf(words, List.of(TO_LABEL));
            if (from >= 0 && to >= 0 && from + 1 < words.size() && to + 1 < words.size()) {
                try {
                    return new StatementPeriod(BancolombiaFundRows.periodDate(words.get(from + 1).text()),
                            BancolombiaFundRows.periodDate(words.get(to + 1).text()));
                } catch (DateTimeException | IllegalArgumentException e) {
                    throw new StatementParseException("invalidPeriod", line.page(), line.number());
                }
            }
        }
        throw new StatementParseException("periodNotFound", 0, 0);
    }

    /** The number after "Cuenta de Inversión:" in the right-hand block; a title line with the same words has no number. */
    private static Account readAccount(List<NumberedLine> lines) {
        for (NumberedLine line : lines) {
            List<TextWord> block = line.text().words().stream().filter(word -> word.x() >= HEADER_MIN_X).toList();
            int at = indexOf(block, ACCOUNT_LABEL);
            if (at >= 0 && at + ACCOUNT_LABEL.size() < block.size()) {
                String number = block.get(at + ACCOUNT_LABEL.size()).text();
                if (DIGITS.matcher(number).matches()) {
                    return Account.identify(INSTITUTION, AccountKind.INVESTMENT_FUND, number);
                }
            }
        }
        throw new StatementParseException("accountNumberNotFound", 0, 0);
    }

    /** The number printed right after a label (unit value, net return); the percent sign is a separate word. */
    private static SourcedDecimal labelled(List<NumberedLine> lines, List<String> label, String field, String sha) {
        for (NumberedLine line : lines) {
            List<TextWord> words = line.text().words();
            int at = indexOf(words, label);
            if (at >= 0) {
                if (at + label.size() >= words.size()) {
                    throw new StatementParseException("summaryAmountMissing", line.page(), line.number(),
                            Map.of("field", field));
                }
                return new SourcedDecimal(BancolombiaFundRows.number(words.get(at + label.size()).text(), line),
                        new SourceRef(sha, line.page(), line.number()));
            }
        }
        throw new StatementParseException("summaryFieldMissing", 0, 0, Map.of("field", field));
    }

    /** The first number of the line that says "over the value of the portfolio" (the fee is printed on two lines). */
    private static SourcedDecimal readAnnualFee(List<NumberedLine> lines, String sha) {
        for (NumberedLine line : lines) {
            if (DocumentLines.key(line.text()).contains(FEE_LINE)) {
                for (TextWord word : line.text().words()) {
                    if (BancolombiaFundRows.isNumber(word.text())) {
                        return new SourcedDecimal(BancolombiaFundRows.number(word.text(), line),
                                new SourceRef(sha, line.page(), line.number()));
                    }
                }
                throw new StatementParseException("summaryAmountMissing", line.page(), line.number(),
                        Map.of("field", "annualFeePercent"));
            }
        }
        throw new StatementParseException("summaryFieldMissing", 0, 0, Map.of("field", "annualFeePercent"));
    }

    // ---------------------------------------------------------------- summary box

    /** The two bands of the summary box. */
    private record Summary(SourcedMoney previousBalance, SourcedDecimal previousUnits, SourcedMoney additions,
            SourcedMoney withdrawals, SourcedMoney netYield, SourcedMoney withholding, SourcedMoney newBalance,
            SourcedDecimal newUnits) {
    }

    private static Summary readSummary(List<NumberedLine> lines, String sha) {
        NumberedLine one = values(lines, BAND_ONE, "previousBalance");
        NumberedLine two = values(lines, BAND_TWO, "netYield");
        SourceRef sourceOne = new SourceRef(sha, one.page(), one.number());
        SourceRef sourceTwo = new SourceRef(sha, two.page(), two.number());
        List<String> a = numbers(one);
        List<String> b = numbers(two);
        return new Summary(
                new SourcedMoney(BancolombiaFundRows.pesos(a.get(0), one), sourceOne),
                new SourcedDecimal(BancolombiaFundRows.number(a.get(1), one), sourceOne),
                new SourcedMoney(BancolombiaFundRows.pesos(a.get(2), one), sourceOne),
                new SourcedMoney(BancolombiaFundRows.pesos(a.get(3), one), sourceOne),
                new SourcedMoney(BancolombiaFundRows.pesos(b.get(0), two), sourceTwo),
                new SourcedMoney(BancolombiaFundRows.pesos(b.get(1), two), sourceTwo),
                new SourcedMoney(BancolombiaFundRows.pesos(b.get(2), two), sourceTwo),
                new SourcedDecimal(BancolombiaFundRows.number(b.get(3), two), sourceTwo));
    }

    /** The values line of a band: the first line after its label with numbers, which must be exactly four. */
    private static NumberedLine values(List<NumberedLine> lines, List<String> label, String field) {
        for (int i = 0; i < lines.size(); i++) {
            String key = DocumentLines.key(lines.get(i).text());
            if (label.stream().allMatch(key::contains)) {
                for (NumberedLine next : lines.subList(i + 1, lines.size())) {
                    int count = numbers(next).size();
                    if (count == BAND_NUMBERS) {
                        return next;
                    }
                    if (count > 0) {
                        throw new StatementParseException("summaryFieldMissing", next.page(), next.number(),
                                Map.of("field", field));
                    }
                }
                throw new StatementParseException("summaryFieldMissing", lines.get(i).page(), lines.get(i).number(),
                        Map.of("field", field));
            }
        }
        throw new StatementParseException("summaryNotFound", 0, 0);
    }

    private static List<String> numbers(NumberedLine line) {
        return line.text().words().stream().map(TextWord::text).filter(BancolombiaFundRows::isNumber).toList();
    }

    // ---------------------------------------------------------------- statement

    private static Statement statement(String sha, Account account, StatementPeriod period, Summary summary,
            SourcedDecimal unitValue, SourcedDecimal netReturn, SourcedDecimal annualFee, List<Row> rows) {
        Map<FundFigure, SourcedMoney> figures = new EnumMap<>(FundFigure.class);
        figures.put(FundFigure.ADDITIONS, summary.additions());
        figures.put(FundFigure.WITHDRAWALS, summary.withdrawals());
        figures.put(FundFigure.NET_YIELD, summary.netYield());
        figures.put(FundFigure.WITHHOLDING, summary.withholding());

        List<Transaction> transactions = new ArrayList<>();
        for (Row row : rows) {
            Money amount = row.kind() == Kind.DEPOSIT ? row.pesos() : row.pesos().negate();
            TransactionType type = switch (row.kind()) {
                case DEPOSIT -> TransactionType.FUND_DEPOSIT;
                case WITHDRAWAL -> TransactionType.FUND_WITHDRAWAL;
                case WITHHOLDING -> TransactionType.WITHHOLDING_TAX;
            };
            transactions.add(new Transaction(row.date(), amount, row.description(), type, Optional.empty(),
                    Optional.of(row.balance()), row.source()));
        }
        if (summary.netYield().money().signum() > 0) {
            transactions.add(new Transaction(period.to(), summary.netYield().money(), NET_YIELD_DESCRIPTION,
                    TransactionType.INTEREST, Optional.empty(), Optional.empty(), summary.netYield().source()));
        }
        return new FundStatement(sha, account, period, summary.previousBalance(), summary.newBalance(),
                summary.previousUnits(), summary.newUnits(), unitValue, figures, netReturn, annualFee, transactions,
                ReconciliationStatus.RECONCILED);
    }

    // ---------------------------------------------------------------- reconciliation

    /** "Expected" is what the rows or components imply; "actual" is what the document prints. */
    private static void reconcile(Summary summary, SourcedDecimal unitValue, List<Row> rows) {
        Money zero = Money.zero(BancolombiaFundRows.COP);
        Money deposits = zero;
        Money withdrawals = zero;
        Money withholding = zero;
        BigDecimal units = summary.previousUnits().value();
        for (Row row : rows) {
            switch (row.kind()) {
                case DEPOSIT -> {
                    deposits = deposits.plus(row.pesos());
                    units = units.add(row.units());
                }
                case WITHDRAWAL -> {
                    withdrawals = withdrawals.plus(row.pesos());
                    units = units.subtract(row.units());
                }
                case WITHHOLDING -> {
                    withholding = withholding.plus(row.pesos());
                    units = units.subtract(row.units());
                }
            }
        }

        Money equation = summary.previousBalance().money().plus(summary.additions().money())
                .minus(summary.withdrawals().money()).plus(summary.netYield().money())
                .minus(summary.withholding().money());
        expect(Check.BALANCE_EQUATION, summary.newBalance().source(), equation, summary.newBalance().money());
        expect(Check.TOTAL_CREDITS, summary.additions().source(), deposits, summary.additions().money());
        expect(Check.TOTAL_DEBITS, summary.withdrawals().source(), withdrawals, summary.withdrawals().money());
        expect(Check.WITHHOLDING, summary.withholding().source(), withholding, summary.withholding().money());

        // Each row rounds its units to the eighth decimal, so the sum may be off by one unit of it per row.
        BigDecimal tolerance = UNIT_TOLERANCE.multiply(BigDecimal.valueOf(rows.size()));
        if (units.subtract(summary.newUnits().value()).abs().compareTo(tolerance) > 0) {
            throw new StatementReconciliationException(Check.UNITS, summary.newUnits().source(), units,
                    summary.newUnits().value());
        }

        BigDecimal value = summary.newUnits().value().multiply(unitValue.value())
                .setScale(PESOS_SCALE, RoundingMode.HALF_UP);
        if (value.compareTo(summary.newBalance().money().amount()) != 0) {
            throw new StatementReconciliationException(Check.UNIT_VALUE, summary.newBalance().source(), value,
                    summary.newBalance().money().amount());
        }
    }

    private static void expect(Check check, SourceRef where, Money expected, Money actual) {
        if (expected.amount().compareTo(actual.amount()) != 0) {
            throw new StatementReconciliationException(check, where, expected, actual);
        }
    }

    // ---------------------------------------------------------------- helpers

    private static List<String> keys(String... labels) {
        return List.of(labels).stream().map(TextNormalizer::key).toList();
    }

    /** Index of the first word that starts the sequence of keys, or -1. */
    private static int indexOf(List<TextWord> words, List<String> keys) {
        for (int i = 0; i + keys.size() <= words.size(); i++) {
            boolean all = true;
            for (int j = 0; j < keys.size() && all; j++) {
                all = BancolombiaFundRows.key(words.get(i + j)).equals(keys.get(j));
            }
            if (all) {
                return i;
            }
        }
        return -1;
    }
}
