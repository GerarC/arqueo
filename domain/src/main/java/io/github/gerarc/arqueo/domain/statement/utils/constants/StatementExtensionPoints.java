package io.github.gerarc.arqueo.domain.statement.utils.constants;

import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.kernelapi.extension.model.ExtensionPoint;

/** The extension points the statements plugin owns. A parser plugin contributes here. */
public final class StatementExtensionPoints {

    private StatementExtensionPoints() {
    }

    /** A strategy that reads one document format into statements. The import checks every result reconciles. */
    public static final ExtensionPoint<StatementParser> PARSER =
            new ExtensionPoint<>("statement.parser", StatementParser.class);
}
