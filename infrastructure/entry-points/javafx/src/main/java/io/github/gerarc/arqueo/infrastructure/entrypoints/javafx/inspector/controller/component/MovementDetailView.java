package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.model.SourceVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.inspector.viewmodel.MovementDetailVm;
import io.github.gerarc.arqueo.uikit.component.atom.AmountLabel;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.component.atom.CopyableText;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.molecule.KeyValueRows;
import io.github.gerarc.arqueo.uikit.component.molecule.Section;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.M;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.XL;

/**
 * What the inspector shows for one movement: description and amount, its facts as aligned rows, and where it
 * appears (one short block of rows per source, because a four-column table does not fit a side panel).
 */
public final class MovementDetailView {

    private final Messages messages;

    public MovementDetailView(Messages messages) {
        this.messages = messages;
    }

    public List<Node> build(MovementDetailVm detail) {
        Label description = new Label(detail.description());
        description.setWrapText(true);
        description.getStyleClass().add("arqueo-inspector-description");
        AmountLabel amount = new AmountLabel(detail.amount(), ignored -> detail.amountText());
        amount.getStyleClass().add("arqueo-kpi-value");

        KeyValueRows facts = new KeyValueRows()
                .add(messages.get("inspector.field.date"), detail.dateText())
                .add(messages.get("inspector.field.account"), detail.accountLabel())
                .add(messages.get("inspector.field.type"), detail.typeText())
                .add(messages.get("inspector.field.category"), detail.categoryText())
                .add(messages.get("inspector.field.kind"), detail.kindText());
        if (detail.internalTransfer()) {
            facts.add(messages.get("inspector.field.flags"), new Badge(messages.get("inspector.flag.internal"),
                    Tone.INFO), null);
        }
        List<Node> nodes = new ArrayList<>(List.of(description, amount, facts));
        nodes.add(new Section(messages.get("inspector.sources", detail.sources().size()), sources(detail)));
        return nodes;
    }

    private Node sources(MovementDetailVm detail) {
        if (detail.sources().isEmpty()) {
            return new EmptyState(messages.get("inspector.sources.empty"));
        }
        VBox blocks = new VBox(XL);
        detail.sources().forEach(source -> blocks.getChildren().add(source(source)));
        return blocks;
    }

    private Node source(SourceVm source) {
        return new KeyValueRows()
                .add(messages.get("inspector.column.period"), source.periodText())
                .add(messages.get("inspector.column.document"), new CopyableText(source.documentPrefix(),
                        source.documentFull(), messages.get("source.copy")), null)
                .add(messages.get("inspector.column.position"), source.positionText())
                .add(messages.get("inspector.column.balance"), source.balanceText());
    }
}
