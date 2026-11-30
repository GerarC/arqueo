package io.github.gerarc.arqueo.domain.transfer.utils.constants;

import io.github.gerarc.arqueo.domain.transfer.model.TransferMatch;

/** Constants of {@link TransferMatch}. */
public final class TransferMatchConstants {

    private TransferMatchConstants() {
    }

    /** Same absolute amount, same booking date, same currency, opposite signs, different accounts. */
    public static final String RULE_SAME_DAY_SAME_AMOUNT = "SAME_DAY_SAME_AMOUNT";
}
