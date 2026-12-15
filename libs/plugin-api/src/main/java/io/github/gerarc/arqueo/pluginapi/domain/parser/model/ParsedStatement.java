package io.github.gerarc.arqueo.pluginapi.domain.parser.model;

import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedTransaction;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.Position;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * A savings-account statement as a parser read it. Arqueo checks that {@code openingBalance} plus the movements
 * equals {@code closingBalance}; a statement that does not add up is rejected and never imported.
 *
 * @param institution    a stable code of the bank (for example {@code mybank}); with the number it identifies the account
 * @param accountNumber  the account number as the document prints it; only its last digits are kept in the clear
 * @param from           first day of the period
 * @param to             last day of the period
 * @param currency       ISO 4217 code, for example {@code USD}
 * @param openingBalance balance at the start of the period
 * @param openingAt      where the opening balance was read
 * @param closingBalance balance at the end of the period
 * @param closingAt      where the closing balance was read
 * @param transactions   the movements, in document order
 */
public record ParsedStatement(String institution, String accountNumber, LocalDate from, LocalDate to,
        String currency, BigDecimal openingBalance, Position openingAt, BigDecimal closingBalance, Position closingAt,
        List<ParsedTransaction> transactions) {

    public ParsedStatement {
        Objects.requireNonNull(institution, "institution");
        Objects.requireNonNull(accountNumber, "accountNumber");
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(openingBalance, "openingBalance");
        Objects.requireNonNull(openingAt, "openingAt");
        Objects.requireNonNull(closingBalance, "closingBalance");
        Objects.requireNonNull(closingAt, "closingAt");
        transactions = List.copyOf(transactions);
    }
}
