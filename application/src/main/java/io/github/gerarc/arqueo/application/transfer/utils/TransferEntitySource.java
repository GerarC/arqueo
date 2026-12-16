package io.github.gerarc.arqueo.application.transfer.utils;

import io.github.gerarc.arqueo.application.data.utils.EntitySource;
import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldType;
import io.github.gerarc.arqueo.domain.transfer.api.ListInternalTransfersServicePort;
import io.github.gerarc.arqueo.domain.transfer.model.InternalTransferView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;

import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.ENTITY_TRANSFER;

/** The active internal transfers between the user's own accounts (they count neither as income nor as expense). */
public final class TransferEntitySource implements EntitySource {

    private static final EntityDescriptor DESCRIPTOR = new EntityDescriptor(ENTITY_TRANSFER, List.of(
            FieldDescriptor.of("id", FieldType.ID),
            FieldDescriptor.of("outflowId", FieldType.ID),
            FieldDescriptor.of("inflowId", FieldType.ID),
            FieldDescriptor.of("fromAccountId", FieldType.ID),
            FieldDescriptor.of("toAccountId", FieldType.ID),
            FieldDescriptor.of("date", FieldType.DATE),
            FieldDescriptor.amount("amount", "currency"),
            FieldDescriptor.of("currency", FieldType.TEXT)));

    private final ListInternalTransfersServicePort transfers;

    public TransferEntitySource(ListInternalTransfersServicePort transfers) {
        this.transfers = Objects.requireNonNull(transfers, "transfers");
    }

    @Override
    public EntityDescriptor descriptor() {
        return DESCRIPTOR;
    }

    @Override
    public List<Map<String, Object>> rows() {
        return transfers.listInternalTransfers(OptionalInt.empty()).stream().map(TransferEntitySource::row).toList();
    }

    private static Map<String, Object> row(InternalTransferView transfer) {
        Map<String, Object> row = new HashMap<>();
        row.put("id", transfer.matchId().toString());
        row.put("outflowId", transfer.outflow().movementId().toString());
        row.put("inflowId", transfer.inflow().movementId().toString());
        row.put("fromAccountId", transfer.outflow().accountId().toString());
        row.put("toAccountId", transfer.inflow().accountId().toString());
        row.put("date", transfer.outflow().date());
        row.put("amount", transfer.outflow().amount().amount().abs());
        row.put("currency", transfer.outflow().amount().currency().getCurrencyCode());
        return row;
    }
}
