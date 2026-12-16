package io.github.gerarc.arqueo.domain.statement.model;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

import static io.github.gerarc.arqueo.domain.statement.utils.constants.PortfolioPositionConstants.MAX_LABEL_LENGTH;

/**
 * One position held at the date of a portfolio snapshot: a cash account, a share or a fund holding.
 *
 * @param kind       what the position is
 * @param label      public name of the position (a ticker or a fund name, never a person); not blank, at most 80
 *                   characters
 * @param quantity   number of units or shares, when the document prints it
 * @param unitPrice  price of one unit at the date of the snapshot, when the document prints it
 * @param costPrice  price paid for one unit, when the document prints it (a share)
 * @param acquiredOn purchase date, when the document prints it
 * @param value      value of the position at the date of the snapshot
 * @param source     where the position was read from
 */
public record PortfolioPosition(
        PositionKind kind,
        String label,
        Optional<BigDecimal> quantity,
        Optional<Money> unitPrice,
        Optional<Money> costPrice,
        Optional<LocalDate> acquiredOn,
        Money value,
        SourceRef source) {

    public PortfolioPosition {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(label, "label");
        Objects.requireNonNull(quantity, "quantity");
        Objects.requireNonNull(unitPrice, "unitPrice");
        Objects.requireNonNull(costPrice, "costPrice");
        Objects.requireNonNull(acquiredOn, "acquiredOn");
        Objects.requireNonNull(value, "value");
        Objects.requireNonNull(source, "source");
        if (label.isBlank() || label.length() > MAX_LABEL_LENGTH) {
            throw new IllegalArgumentException("a position label must have 1 to " + MAX_LABEL_LENGTH + " characters");
        }
    }
}
