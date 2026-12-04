package io.github.gerarc.arqueo.application.transfer.utils.constants;

import io.github.gerarc.arqueo.application.transfer.utils.TransferMatcher;
import io.github.gerarc.arqueo.domain.transfer.model.TransferCandidate;

import java.util.Comparator;

/** Constants of {@link TransferMatcher}. */
public final class TransferMatcherConstants {

    private TransferMatcherConstants() {
    }

    public static final Comparator<TransferCandidate> ORDER = Comparator
            .comparing(TransferCandidate::accountId)
            .thenComparing(TransferCandidate::movementId);
}
