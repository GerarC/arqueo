package io.github.gerarc.arqueo.domain.transfer.api;

import io.github.gerarc.arqueo.domain.transfer.model.TransferDetectionResult;

/** Finds the internal transfers between own accounts and registers them. */
public interface DetectInternalTransfersServicePort {

    /** Registers every new pair found as an active match; removed pairs are never created again. */
    TransferDetectionResult detectInternalTransfers();
}
