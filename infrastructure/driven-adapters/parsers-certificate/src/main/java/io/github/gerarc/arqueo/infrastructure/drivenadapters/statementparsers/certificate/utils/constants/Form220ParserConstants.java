package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.certificate.utils.constants;

import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.certificate.parser.Form220Parser;

import java.util.Comparator;
import java.util.regex.Pattern;

/** Constants of {@link Form220Parser}. */
public final class Form220ParserConstants {

    private Form220ParserConstants() {
    }

    public static final String TITLE = TextNormalizer.key("Certificado de Ingresos y Retenciones por Rentas de Trabajo");

    public static final String GRAVABLE = TextNormalizer.key("gravable");

    public static final Pattern BOX = Pattern.compile("\\d{2}");

    /** A taxable year printed after the "gravable" label. */
    public static final Pattern YEAR = Pattern.compile("\\d{4}");

    public static final double BOX_COLUMN_X = 460.6;

    public static final double BOX_COLUMN_TOLERANCE = 8.0;

    public static final double LINE_TOLERANCE = 3.0;

    public static final int FIRST_BOX = 36;

    public static final int LAST_BOX = 60;

    public static final int HEADER_WORD_LIMIT = 40;
    public static final Comparator<TextWord> READING_ORDER =
            Comparator.comparingDouble(TextWord::y).thenComparingDouble(TextWord::x);
}
