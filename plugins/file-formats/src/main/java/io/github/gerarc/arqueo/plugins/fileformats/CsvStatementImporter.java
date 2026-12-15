package io.github.gerarc.arqueo.plugins.fileformats;

import io.github.gerarc.arqueo.pluginapi.domain.importing.spi.FileImporter;
import io.github.gerarc.arqueo.pluginapi.domain.parser.exception.StatementFormatException;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.MovementKind;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedStatement;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedTransaction;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.Position;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads one statement from a CSV file: a first line {@code institution,account,currency,from,to,opening,closing}
 * and then one {@code date,amount,description} line per movement (the description may contain commas). Dates are
 * ISO, amounts plain decimals with a dot. Arqueo checks that the balances add up.
 */
final class CsvStatementImporter implements FileImporter {

    @Override
    public List<ParsedStatement> read(byte[] content) {
        String[] lines = new String(content, StandardCharsets.UTF_8).split("\\R");
        if (lines.length < 2) {
            throw new StatementFormatException("tooShort", 1, 1);
        }
        try {
            String[] head = lines[0].split(",", -1);
            if (head.length != 7) {
                throw new StatementFormatException("badHeader", 1, 1);
            }
            Position opening = new Position(1, 1);
            List<ParsedTransaction> movements = new ArrayList<>();
            for (int i = 1; i < lines.length; i++) {
                if (lines[i].isBlank()) {
                    continue;
                }
                String[] cells = lines[i].split(",", 3);
                if (cells.length != 3) {
                    throw new StatementFormatException("badRow", 1, i + 1);
                }
                BigDecimal amount = new BigDecimal(cells[1].trim());
                MovementKind kind = amount.signum() >= 0 ? MovementKind.INCOME : MovementKind.EXPENSE;
                movements.add(new ParsedTransaction(LocalDate.parse(cells[0].trim()), amount, cells[2].trim(), kind,
                        new Position(1, i + 1)));
            }
            return List.of(new ParsedStatement(head[0].trim(), head[1].trim(), LocalDate.parse(head[3].trim()),
                    LocalDate.parse(head[4].trim()), head[2].trim(), new BigDecimal(head[5].trim()), opening,
                    new BigDecimal(head[6].trim()), opening, movements));
        } catch (NumberFormatException | DateTimeParseException e) {
            throw new StatementFormatException("badValue", 1, 1);
        }
    }
}
