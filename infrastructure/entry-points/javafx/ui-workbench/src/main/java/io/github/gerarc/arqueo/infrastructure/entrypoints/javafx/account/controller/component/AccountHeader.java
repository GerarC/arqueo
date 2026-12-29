package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller.component;

import static io.github.gerarc.arqueo.domain.coverage.utils.constants.YearConstants.ALL_YEARS;
import io.github.gerarc.arqueo.uikit.util.node.Nodes;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.AccountNode;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.utils.constants.AccountHeaderConstants.BREADCRUMB_SEPARATOR;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.M;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/** The top of an account view: title, technical name, link and rename buttons, and the previous account line. */
public final class AccountHeader {

    private final Messages messages;
    private final Function<UUID, Optional<String>> previousLabel;
    private final Label title = new Label();
    private final Label technical = new Label();
    private final Label previous = new Label();
    private final Label breadcrumb = new Label();
    private final Tooltip titleTip = new Tooltip();
    private final VBox root = new VBox(S);
    private AccountNode current;

    public AccountHeader(Messages messages, Consumer<AccountNode> onRename, Consumer<AccountNode> onLink,
            Function<UUID, Optional<String>> previousLabel) {
        this.messages = messages;
        this.previousLabel = previousLabel;
        title.getStyleClass().add("uk-section-title");
        title.setTooltip(titleTip);
        technical.getStyleClass().add("uk-muted");
        previous.getStyleClass().add("uk-muted");
        breadcrumb.getStyleClass().add("uk-muted");
        show(technical, false);
        show(previous, false);
        Button rename = action("alias.action.rename", onRename);
        Button link = action("link.action.link", onLink);
        title.setWrapText(true);
        link.setMinWidth(Region.USE_PREF_SIZE);
        rename.setMinWidth(Region.USE_PREF_SIZE);
        FlowPane line = new FlowPane(M, S, title, technical, link, rename);
        line.setAlignment(Pos.CENTER_LEFT);
        root.getChildren().addAll(breadcrumb, line, previous);
    }

    public Node node() {
        return root;
    }

    /** Updates the names shown (after a rename or a language change). */
    public void label(AccountNode account) {
        this.current = account;
        String year = account.year() == ALL_YEARS ? messages.get("nav.all") : String.valueOf(account.year());
        title.setText(messages.get("account.view.title", account.label(), year));
        breadcrumb.setText(account.institution().isEmpty()
                ? year : String.join(BREADCRUMB_SEPARATOR, year, account.institution()));
        titleTip.setText(account.tooltip());
        setText(technical, technicalText(account));
        setText(previous, account.previousAccountId().flatMap(previousLabel)
                .map(text -> messages.get("link.view.previous", text)).orElse(""));
    }

    private Button action(String key, Consumer<AccountNode> handler) {
        Button button = new Button(messages.get(key));
        button.setOnAction(_ -> {
            if (current != null) {
                handler.accept(current);
            }
        });
        return button;
    }

    private static void setText(Label label, String text) {
        label.setText(text);
        show(label, !text.isEmpty());
    }

    private static void show(Label label, boolean visible) {
        Nodes.show(label, visible);
    }

    /** The technical name of an aliased account (the tooltip is "alias (technical)"); empty without an alias. */
    private static String technicalText(AccountNode account) {
        if (account.alias().filter(alias -> !alias.isBlank()).isEmpty()) {
            return "";
        }
        String tooltip = account.tooltip();
        String alias = account.alias().get();
        if (!tooltip.startsWith(alias)) {
            return tooltip;
        }
        String rest = tooltip.substring(alias.length()).strip();
        if (rest.startsWith("(") && rest.endsWith(")")) {
            rest = rest.substring(1, rest.length() - 1);
        }
        return rest;
    }
}
