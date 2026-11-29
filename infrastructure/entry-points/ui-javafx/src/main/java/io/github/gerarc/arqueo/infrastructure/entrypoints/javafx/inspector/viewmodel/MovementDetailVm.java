package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.viewmodel;

import java.math.BigDecimal;
import java.util.List;

/**
 * What the inspector shows about one movement, with every text already translated.
 *
 * @param description      the description of the primary source
 * @param dateText         the booking date with the day of the week
 * @param accountLabel     the account
 * @param amount           the signed amount (for the colour of the amount label)
 * @param amountText       the amount as it is shown
 * @param typeText         the type of the movement
 * @param kindText         how the analytics count it (income, expense, internal, investment)
 * @param internalTransfer whether it is one side of an active internal transfer
 * @param sources          where it appears, the primary source first
 * @param categoryText     the effective category (a dash when it has none)
 */
public record MovementDetailVm(String description, String dateText, String accountLabel, BigDecimal amount,
        String amountText, String typeText, String kindText, boolean internalTransfer, List<SourceVm> sources,
        String categoryText) {

    public MovementDetailVm {
        sources = List.copyOf(sources);
    }

    /** A detail with no category text. */
    public MovementDetailVm(String description, String dateText, String accountLabel, BigDecimal amount,
            String amountText, String typeText, String kindText, boolean internalTransfer, List<SourceVm> sources) {
        this(description, dateText, accountLabel, amount, amountText, typeText, kindText, internalTransfer, sources,
                "");
    }

    /** One place the movement appears. */
    public record SourceVm(String periodText, String documentPrefix, String documentFull, String positionText,
            String description, String balanceText) {
    }
}
