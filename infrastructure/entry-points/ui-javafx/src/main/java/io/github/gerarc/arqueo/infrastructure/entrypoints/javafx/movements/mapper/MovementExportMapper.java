package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.mapper;

import io.github.gerarc.arqueo.domain.export.model.TabularExport;
import io.github.gerarc.arqueo.domain.movement.model.MovementList;
import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.EnumLabels;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.utils.constants.MovementExportMapperConstants.FLAG_SEPARATOR;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.utils.constants.MovementExportMapperConstants.HASH_PREFIX;

/**
 * Turns the movements into the table of a file. The headers, the account names, the types and the flags are in the
 * language of the window; dates are ISO and amounts plain numbers with a dot, so a spreadsheet reads them whatever its
 * own locale is.
 */
public final class MovementExportMapper {

    private final Messages messages;
    private final EnumLabels labels;
    private final Function<UUID, String> accountLabel;

    public MovementExportMapper(Messages messages, EnumLabels labels, Function<UUID, String> accountLabel) {
        this.messages = messages;
        this.labels = labels;
        this.accountLabel = accountLabel;
    }

    public TabularExport map(List<MovementView> movements) {
        List<String> headers = List.of(
                messages.get("export.movements.date"), messages.get("export.movements.account"),
                messages.get("export.movements.description"), messages.get("export.movements.type"),
                messages.get("export.movements.amount"), messages.get("export.movements.currency"),
                messages.get("export.movements.balance"), messages.get("export.movements.document"),
                messages.get("export.movements.page"), messages.get("export.movements.line"),
                messages.get("export.movements.flags"));
        List<List<String>> rows = new ArrayList<>();
        for (MovementView movement : movements) {
            rows.add(row(movement));
        }
        return new TabularExport(headers, rows);
    }

    public TabularExport map(MovementList list) {
        return map(list.rows());
    }

    private List<String> row(MovementView movement) {
        SourceRef primary = movement.sources().get(0);
        String hash = primary.fileSha256();
        List<String> flags = new ArrayList<>();
        if (movement.internalTransfer()) {
            flags.add(messages.get("movements.flag.internal"));
        }
        if (movement.anomaly()) {
            flags.add(messages.get("movements.flag.anomaly"));
        }
        return List.of(
                movement.date().toString(),
                accountLabel.apply(movement.accountId()),
                movement.description(),
                labels.transactionType(movement.type()),
                movement.amount().amount().toPlainString(),
                movement.amount().currency().getCurrencyCode(),
                movement.balanceAfter().map(balance -> balance.amount().toPlainString()).orElse(""),
                hash.substring(0, Math.min(HASH_PREFIX, hash.length())),
                String.valueOf(primary.page()),
                String.valueOf(primary.line()),
                String.join(FLAG_SEPARATOR, flags));
    }
}
