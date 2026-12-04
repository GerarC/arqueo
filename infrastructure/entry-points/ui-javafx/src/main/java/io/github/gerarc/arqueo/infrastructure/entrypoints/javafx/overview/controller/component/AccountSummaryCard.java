package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.controller.component;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel.AccountCardVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.overview.viewmodel.BadgeVm;
import io.github.gerarc.arqueo.uikit.component.atom.Badge;
import io.github.gerarc.arqueo.uikit.component.molecule.Banner;
import io.github.gerarc.arqueo.uikit.component.molecule.Card;
import io.github.gerarc.arqueo.uikit.component.molecule.KeyValueRows;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.M;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.XS;

/**
 * One account of a year, kept short: the title line carries the "open movements" link, then one line with the
 * statements and how they reconcile, then three aligned rows (periods, gaps, balance breaks). A problem is written in
 * the warning colour; no problem is a muted word, so the cards of a year can be compared at a glance.
 */
public final class AccountSummaryCard {

    private final Messages messages;
    private final BiConsumer<Integer, UUID> onOpenAccount;

    public AccountSummaryCard(Messages messages, BiConsumer<Integer, UUID> onOpenAccount) {
        this.messages = messages;
        this.onOpenAccount = onOpenAccount;
    }

    public Card build(int year, AccountCardVm vm) {
        Button open = new Button(messages.get("overview.account.openMovements"));
        open.getStyleClass().add("uk-link-button");
        open.setMinWidth(Region.USE_PREF_SIZE);
        open.setOnAction(event -> onOpenAccount.accept(year, vm.accountId()));

        KeyValueRows rows = new KeyValueRows()
                .add(messages.get("overview.account.covered"), String.join(", ", vm.covered()))
                .add(messages.get("overview.account.gaps"), problems(vm.gaps(), "overview.account.noGaps"), null)
                .add(messages.get("overview.account.balanceBreaks"),
                        problems(vm.balanceBreaks(), "overview.account.noBalanceBreaks"), null);
        VBox body = new VBox(M, statements(vm), rows);
        vm.yearEndWarning().ifPresent(text -> body.getChildren().add(new Banner(Tone.WARNING, text)));

        Card card = new Card(vm.title(), body).action(open);
        card.getStyleClass().add("uk-card-lifted");
        if (!vm.tooltip().equals(vm.title())) {
            Tooltip.install(card, new Tooltip(vm.tooltip()));
        }
        return card;
    }

    private HBox statements(AccountCardVm vm) {
        Label count = new Label(vm.statementCount());
        count.setMinWidth(Region.USE_PREF_SIZE);
        FlowPane badges = new FlowPane(S, XS);
        for (BadgeVm badge : vm.statementBadges()) {
            badges.getChildren().add(new Badge(badge.text(), badge.tone()));
        }
        HBox line = new HBox(S, count, badges);
        line.setAlignment(Pos.CENTER_LEFT);
        return line;
    }

    private Label problems(List<String> items, String noneKey) {
        Label label = new Label(items.isEmpty() ? messages.get(noneKey) : String.join("; ", items));
        label.setWrapText(true);
        label.setAlignment(Pos.CENTER_RIGHT);
        label.getStyleClass().add(items.isEmpty() ? "uk-muted" : "uk-text-warning");
        return label;
    }
}
