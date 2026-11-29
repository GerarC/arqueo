package io.github.gerarc.arqueo.domain.audit.model;

import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * One stored statement with the figures that reconcile it: opening balance plus the net of its lines
 * should be the closing balance.
 *
 * @param accountId      the account
 * @param kind           the kind of product
 * @param currency       the currency of the statement
 * @param period         the days it covers
 * @param parserId       id of the parser that read it
 * @param sha256         SHA-256 of the file
 * @param opening        balance at the start, when the document prints one
 * @param closing        balance at the end
 * @param net            sum of the amounts of the lines of the statement
 * @param reconciliation outcome of the checks made when it was imported
 */
public record StatementCheck(UUID accountId, AccountKind kind, Currency currency, StatementPeriod period,
        String parserId, String sha256, Optional<BigDecimal> opening, BigDecimal closing, BigDecimal net,
        ReconciliationStatus reconciliation) {

    /** Differences up to this amount are rounding noise. */
    private static final BigDecimal TOLERANCE = new BigDecimal("0.01");

    public StatementCheck {
        Objects.requireNonNull(accountId, "accountId");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(period, "period");
        Objects.requireNonNull(parserId, "parserId");
        Objects.requireNonNull(sha256, "sha256");
        Objects.requireNonNull(opening, "opening");
        Objects.requireNonNull(closing, "closing");
        Objects.requireNonNull(net, "net");
        Objects.requireNonNull(reconciliation, "reconciliation");
    }

    /** Closing balance minus (opening balance plus net); empty when the document prints no opening balance. */
    public Optional<BigDecimal> difference() {
        return opening.map(value -> closing.subtract(value.add(net)));
    }

    /** Whether the figures chain; true when there is nothing to compare. */
    public boolean chains() {
        return difference().map(value -> value.abs().compareTo(TOLERANCE) <= 0).orElse(true);
    }
}
