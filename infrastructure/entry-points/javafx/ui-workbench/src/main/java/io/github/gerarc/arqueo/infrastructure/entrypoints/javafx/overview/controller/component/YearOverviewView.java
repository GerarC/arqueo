package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.controller.component;

import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel.RejectedGroupVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel.YearOverviewVm;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.component.atom.EmptyState;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.molecule.ResponsiveGrid;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.utils.constants.YearOverviewControllerConstants.CARD_MIN_WIDTH;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.XL;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/** Builds the summary tab of a year: a card per account and the documents that were not imported. */
public final class YearOverviewView {

    private final Messages messages;
    private final AccountSummaryCard accountCard;

    public YearOverviewView(Messages messages, BiConsumer<Integer, UUID> onOpenAccount) {
        this.messages = messages;
        this.accountCard = new AccountSummaryCard(messages, onOpenAccount);
    }

    public List<Node> content(YearOverviewVm overview) {
        List<Node> nodes = new ArrayList<>();
        if (overview.isEmpty()) {
            nodes.add(new EmptyState(messages.get("overview.empty")));
        }
        if (!overview.cards().isEmpty()) {
            ResponsiveGrid grid = new ResponsiveGrid(CARD_MIN_WIDTH, XL);
            overview.cards().forEach(card -> grid.getChildren().add(accountCard.build(overview.year(), card)));
            nodes.add(grid);
        }
        if (!overview.rejected().isEmpty()) {
            nodes.add(rejected(overview.rejected()));
        }
        return nodes;
    }

    private Card rejected(List<RejectedGroupVm> groups) {
        VBox body = new VBox(S);
        for (RejectedGroupVm group : groups) {
            Label reason = new Label(group.reason());
            reason.setWrapText(true);
            Label count = new MutedLabel(group.countText());
            body.getChildren().add(new HBox(S, new Badge(group.status().text(), group.status().tone()), reason, count));
        }
        return new Card(messages.get("overview.rejected.title"), body);
    }
}
