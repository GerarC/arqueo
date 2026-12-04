package io.github.gerarc.arqueo.domain.transfer.api;

import io.github.gerarc.arqueo.domain.transfer.model.InternalTransferView;

import java.util.List;
import java.util.OptionalInt;

/** Lists the active internal transfers. */
public interface ListInternalTransfersServicePort {

    /**
     * @param year the booking-date year of the pair, or empty for all years
     */
    List<InternalTransferView> listInternalTransfers(OptionalInt year);
}
