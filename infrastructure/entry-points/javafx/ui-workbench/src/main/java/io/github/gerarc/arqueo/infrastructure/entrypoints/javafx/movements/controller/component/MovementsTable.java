package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.movements.viewmodel.MovementRowVm;
import io.github.gerarc.arqueo.uikit.component.atom.AmountLabel;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.component.atom.CopyableText;
import io.github.gerarc.arqueo.uikit.component.organism.DataTable;
import io.github.gerarc.arqueo.uikit.component.organism.model.ColumnOption;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import io.github.gerarc.arqueo.uikit.util.tooltip.QuickTooltip;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;

import java.util.Comparator;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.XS;

/** The movements table: its columns, the flag badges and the copyable source cell. */
public final class MovementsTable {

    private final Messages messages;
    private final DataTable<MovementRowVm> table = new DataTable<>();

    public MovementsTable(Messages messages, DisplayFormats formats, boolean combined) {
        this.messages = messages;
        table.formattedColumn(messages.get("movements.column.date"), MovementRowVm::date, formats::date,
                ColumnOption.SINGLE_LINE);
        if (combined) {
            table.column(messages.get("movements.column.account"), MovementRowVm::accountLabel,
                    ColumnOption.PHONE_HIDDEN);
        }
        table.column(messages.get("movements.column.description"), MovementRowVm::description, ColumnOption.PRIMARY)
                .column(messages.get("movements.column.type"), MovementRowVm::typeText, ColumnOption.SECONDARY)
                .column(messages.get("movements.column.category"), MovementRowVm::categoryText,
                        ColumnOption.PHONE_HIDDEN)
                .nodeColumn(messages.get("movements.column.amount"),
                        row -> new AmountLabel(row.amount(), ignored -> row.amountText()),
                        Comparator.comparing(MovementRowVm::amount), MovementRowVm::amountText,
                        ColumnOption.RIGHT, ColumnOption.MONO)
                .column(messages.get("movements.column.balance"), MovementRowVm::balanceText,
                        ColumnOption.SECONDARY, ColumnOption.RIGHT, ColumnOption.MONO, ColumnOption.UNSORTABLE)
                .nodeColumn(messages.get("movements.column.flags"), this::flagsCell, null, ColumnOption.PHONE_HIDDEN)
                .nodeColumn(messages.get("movements.column.source"), this::sourceCell, null, ColumnOption.PHONE_HIDDEN)
                .placeholder(messages.get("movements.empty"), messages.get("movements.empty.hint"));
    }

    public DataTable<MovementRowVm> node() {
        return table;
    }

    /** Badges for an internal transfer and for an anomaly (an unusually large amount for its kind). */
    private Node flagsCell(MovementRowVm row) {
        HBox flags = new HBox(XS);
        if (row.internalTransfer()) {
            flags.getChildren().add(new Badge(messages.get("movements.flag.internal"), Tone.INFO));
        }
        if (row.anomaly()) {
            Badge anomaly = new Badge(messages.get("movements.flag.anomaly"), Tone.WARNING);
            QuickTooltip.install(anomaly, messages.get("movements.flag.anomaly.tooltip"));
            flags.getChildren().add(anomaly);
        }
        return flags;
    }

    private Node sourceCell(MovementRowVm row) {
        CopyableText source = new CopyableText(row.sourceText(), row.sourceCopyValue(),
                messages.get("source.copy"));
        Tooltip.install(source, new Tooltip(row.sourceTooltip()));
        return source;
    }
}
