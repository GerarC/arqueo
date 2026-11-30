package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants;

import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser.BancolombiaCardParser;

/** Constants of {@link BancolombiaCardParser}. */
public final class BancolombiaCardParserConstants {

    private BancolombiaCardParserConstants() {
    }

    public static final String PARSER_ID = "bancolombia-card";

    public static final Institution INSTITUTION = new Institution("bancolombia");
}
