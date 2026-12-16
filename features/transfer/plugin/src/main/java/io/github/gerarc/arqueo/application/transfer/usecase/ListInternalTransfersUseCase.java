package io.github.gerarc.arqueo.application.transfer.usecase;

import io.github.gerarc.arqueo.domain.transfer.api.ListInternalTransfersServicePort;
import io.github.gerarc.arqueo.domain.transfer.model.InternalTransferView;
import io.github.gerarc.arqueo.domain.transfer.spi.TransferMatchQueryPort;

import java.util.List;
import java.util.Objects;
import java.util.OptionalInt;

/** Lists the active internal transfers. */
public final class ListInternalTransfersUseCase implements ListInternalTransfersServicePort {

    private final TransferMatchQueryPort queries;

    public ListInternalTransfersUseCase(TransferMatchQueryPort queries) {
        this.queries = Objects.requireNonNull(queries, "queries");
    }

    @Override
    public List<InternalTransferView> listInternalTransfers(OptionalInt year) {
        return queries.findActive(year);
    }
}
