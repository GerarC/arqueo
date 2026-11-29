package io.github.gerarc.arqueo.domain.tax.model;

import java.util.List;

/** Request to replace the income-tax table (art. 241) of a year; an empty list clears it. */
public record SetTaxBracketsCommand(int year, List<TaxBracket> brackets) {

    public SetTaxBracketsCommand {
        brackets = List.copyOf(brackets);
    }
}
