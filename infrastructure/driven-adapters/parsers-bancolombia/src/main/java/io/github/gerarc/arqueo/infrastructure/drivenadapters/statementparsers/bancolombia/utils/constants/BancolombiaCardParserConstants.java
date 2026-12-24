package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.statement.model.ParserFormat;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaCardParser;

/** Constants of {@link BancolombiaCardParser}. */
public final class BancolombiaCardParserConstants {

    private BancolombiaCardParserConstants() {
    }

    public static final String PARSER_ID = "bancolombia-card";

    public static final Institution INSTITUTION = new Institution("bancolombia");

    /** What this parser reads; the brand name is shown as it is in every language. */
    public static final ParserFormat FORMAT = new ParserFormat(INSTITUTION, "Bancolombia", "Bancol", AccountKind.CREDIT_CARD);
}
