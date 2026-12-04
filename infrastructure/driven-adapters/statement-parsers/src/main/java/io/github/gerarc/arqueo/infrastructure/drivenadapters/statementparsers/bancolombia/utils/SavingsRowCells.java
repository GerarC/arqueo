package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils;

import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.shared.utils.AmountParser;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.Columns;

import java.util.ArrayList;
import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.*;

/**
 * The cells of one movement row of a savings statement, sorted by the column each word falls in: the description on
 * the left (a long one may run on into the branch column; only words that continue it are accepted there), then the value and the balance (right-aligned under headers that are not). Words are fed in reading
 * order; a word in a place the layout does not allow fails loudly instead of being dropped.
 */
public final class SavingsRowCells {

    private final List<String> description = new ArrayList<>();
    private TextWord value;
    private TextWord balance;
    private double descriptionEnd = Double.NEGATIVE_INFINITY;

    /** Sorts the word into its column. */
    public void accept(TextWord word, Columns columns, NumberedLine line) {
        if (word.x() >= columns.valueX() - COLUMN_MARGIN) {
            acceptAmount(word, columns, line);
        } else if (word.x() >= columns.branchX() - BRANCH_ZONE_MARGIN) {
            if (description.isEmpty() || word.x() - descriptionEnd > DESCRIPTION_CONTINUATION_GAP) {
                throw new StatementParseException("unexpectedWordInBranchZone", line.page(), line.number());
            }
            addDescription(word);
        } else {
            addDescription(word);
        }
    }

    private void addDescription(TextWord word) {
        description.add(word.text());
        descriptionEnd = word.x() + word.width();
    }

    private void acceptAmount(TextWord word, Columns columns, NumberedLine line) {
        if (!AmountParser.isAmount(word.text(), AMOUNT_LOCALE)) {
            throw new StatementParseException("unexpectedWordInAmountZone", line.page(), line.number());
        }
        if (word.x() >= columns.balanceX() - COLUMN_MARGIN) {
            if (balance != null) {
                throw new StatementParseException("duplicateBalance", line.page(), line.number());
            }
            balance = word;
        } else {
            if (value != null) {
                throw new StatementParseException("duplicateValue", line.page(), line.number());
            }
            value = word;
        }
    }

    /** Fails when the row lacks its value, its balance or its description. */
    public void requireComplete(NumberedLine line) {
        if (value == null || balance == null) {
            throw new StatementParseException("missingAmount", line.page(), line.number());
        }
        if (description.isEmpty()) {
            throw new StatementParseException("missingDescription", line.page(), line.number());
        }
    }

    public TextWord value() {
        return value;
    }

    public TextWord balance() {
        return balance;
    }

    public String description() {
        return String.join(" ", description);
    }
}
