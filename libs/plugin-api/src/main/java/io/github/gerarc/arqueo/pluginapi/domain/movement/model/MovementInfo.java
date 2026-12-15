package io.github.gerarc.arqueo.pluginapi.domain.movement.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One transaction.
 *
 * @param date             the day
 * @param amount           signed: negative leaves the account
 * @param currency         ISO 4217 code
 * @param description      as the document prints it
 * @param internalTransfer true when it moves money between the user's own accounts (count it as neither income nor
 *                         expense)
 */
public record MovementInfo(LocalDate date, BigDecimal amount, String currency, String description,
        boolean internalTransfer) {
}
