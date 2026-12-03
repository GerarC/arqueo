package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.certificate.parser;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.certificate.utils.constants.Form220ParserConstants.BOX;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.certificate.utils.constants.Form220ParserConstants.BOX_COLUMN_TOLERANCE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.certificate.utils.constants.Form220ParserConstants.BOX_COLUMN_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.certificate.utils.constants.Form220ParserConstants.FIRST_BOX;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.certificate.utils.constants.Form220ParserConstants.GRAVABLE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.certificate.utils.constants.Form220ParserConstants.LAST_BOX;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.certificate.utils.constants.Form220ParserConstants.LINE_TOLERANCE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.certificate.utils.constants.Form220ParserConstants.TITLE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.certificate.utils.constants.Form220ParserConstants.YEAR;

import io.github.gerarc.arqueo.domain.certificate.exception.IncomeCertificateException;
import io.github.gerarc.arqueo.domain.certificate.model.IncomeCertificate;
import io.github.gerarc.arqueo.domain.certificate.spi.IncomeCertificateParser;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Reads the certificate of income and withholdings by labor income and pensions (DIAN form 220). It is recognised by
 * its title. The boxes 36 to 60 are found by their number, printed in a column at a fixed horizontal position; the value
 * is what follows on the same line. A dash means the box is empty (absent), "$ 0" means zero. Checks: the boxes 36 to 51
 * add up to the box 52, and the boxes 60 and 74 to the box 75 when all three are printed.
 */
public final class Form220Parser implements IncomeCertificateParser {

    private final System.Logger log = System.getLogger(Form220Parser.class.getName());

    @Override
    public boolean supports(ExtractedDocument document) {
        for (PageContent page : document.pages()) {
            StringBuilder text = new StringBuilder();
            page.words().stream().sorted(Comparator.comparingDouble(TextWord::y).thenComparingDouble(TextWord::x))
                    .limit(40).forEach(word -> text.append(word.text()).append(' '));
            if (TextNormalizer.key(text.toString()).contains(TITLE)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public IncomeCertificate parse(ExtractedDocument document) {
        log.log(System.Logger.Level.DEBUG, "Parser {0} started, {1} pages", "Form220Parser", document.pages().size());
        IncomeCertificate result = parseDocument(document);
        log.log(System.Logger.Level.DEBUG, "Parser {0} finished", "Form220Parser");
        return result;
    }

    private IncomeCertificate parseDocument(ExtractedDocument document) {
        Map<Integer, BigDecimal> boxes = new TreeMap<>();
        Integer year = null;
        LocalDate from = null;
        LocalDate to = null;
        for (PageContent page : document.pages()) {
            for (List<TextWord> line : lines(page.words())) {
                if (year == null) {
                    year = yearOf(line);
                }
                if (from == null) {
                    from = dateAfter(line, "DE:");
                }
                if (to == null) {
                    to = dateAfter(line, "A:");
                }
                readBox(line, boxes);
            }
        }
        if (year == null) {
            throw IncomeCertificateException.unreadable("year");
        }
        if (from == null || to == null) {
            throw IncomeCertificateException.unreadable("period");
        }
        check(boxes);
        return new IncomeCertificate(document.sha256(), year, from, to, boxes);
    }

    private static List<List<TextWord>> lines(List<TextWord> words) {
        List<TextWord> sorted = new ArrayList<>(words);
        sorted.sort(Comparator.comparingDouble(TextWord::y));
        List<List<TextWord>> lines = new ArrayList<>();
        List<TextWord> current = new ArrayList<>();
        double lineY = 0;
        for (TextWord word : sorted) {
            if (!current.isEmpty() && Math.abs(word.y() - lineY) > LINE_TOLERANCE) {
                lines.add(inOrder(current));
                current = new ArrayList<>();
            }
            if (current.isEmpty()) {
                lineY = word.y();
            }
            current.add(word);
        }
        if (!current.isEmpty()) {
            lines.add(inOrder(current));
        }
        return lines;
    }

    private static List<TextWord> inOrder(List<TextWord> line) {
        return line.stream().sorted(Comparator.comparingDouble(TextWord::x)).toList();
    }

    private static Integer yearOf(List<TextWord> line) {
        for (int i = 0; i + 1 < line.size(); i++) {
            if (TextNormalizer.key(line.get(i).text()).equals(GRAVABLE) && YEAR.matcher(line.get(i + 1).text()).matches()) {
                return Integer.parseInt(line.get(i + 1).text());
            }
        }
        return null;
    }

    /** The date written as three words (year, month, day) after a label such as "DE:" or "A:". */
    private static LocalDate dateAfter(List<TextWord> line, String label) {
        for (int i = 0; i + 3 < line.size(); i++) {
            if (line.get(i).text().equals(label)) {
                try {
                    return LocalDate.of(Integer.parseInt(line.get(i + 1).text()),
                            Integer.parseInt(line.get(i + 2).text()), Integer.parseInt(line.get(i + 3).text()));
                } catch (NumberFormatException | DateTimeException _) {
                    throw IncomeCertificateException.unreadable("period");
                }
            }
        }
        return null;
    }

    private static void readBox(List<TextWord> line, Map<Integer, BigDecimal> boxes) {
        int at = boxIndex(line);
        if (at < 0) {
            return;
        }
        int number = Integer.parseInt(line.get(at).text());
        List<String> value = line.subList(at + 1, line.size()).stream().map(TextWord::text)
                .filter(text -> !text.equals("$")).toList();
        if (!value.isEmpty() && !value.getFirst().equals("-")) {
            boxes.put(number, amount(String.join("", value), number));
        }
    }

    /** Index of the first word that is a box number (in the box column, between the first and last box); -1 if none. */
    private static int boxIndex(List<TextWord> line) {
        for (int i = 0; i < line.size(); i++) {
            if (isBoxNumber(line.get(i))) {
                return i;
            }
        }
        return -1;
    }

    private static boolean isBoxNumber(TextWord word) {
        if (!BOX.matcher(word.text()).matches() || Math.abs(word.x() - BOX_COLUMN_X) > BOX_COLUMN_TOLERANCE) {
            return false;
        }
        int number = Integer.parseInt(word.text());
        return number >= FIRST_BOX && number <= LAST_BOX;
    }

    private static BigDecimal amount(String text, int box) {
        try {
            return new BigDecimal(text.replace(".", "").replace(',', '.'));
        } catch (NumberFormatException _) {
            throw IncomeCertificateException.unreadable("box" + box);
        }
    }

    private static void check(Map<Integer, BigDecimal> boxes) {
        BigDecimal total = BigDecimal.ZERO;
        for (int box = FIRST_BOX; box <= 51; box++) {
            total = total.add(boxes.getOrDefault(box, BigDecimal.ZERO));
        }
        if (!boxes.containsKey(52)) {
            throw IncomeCertificateException.unreadable("box52");
        }
        if (total.compareTo(boxes.get(52)) != 0) {
            throw IncomeCertificateException.totalMismatch("box52");
        }
    }
}
