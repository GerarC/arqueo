package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.account.controller.component;

import io.github.gerarc.arqueo.domain.analytics.api.GetAccountFiguresServicePort;
import io.github.gerarc.arqueo.domain.analytics.model.AccountFigures;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.presenter.BackgroundCalls;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shell.model.UiContext;
import io.github.gerarc.arqueo.uikit.util.node.Nodes;
import javafx.scene.Node;
import javafx.scene.control.Label;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** The average balance and the rates of the account on screen, when a statement of the year prints them. */
public final class AccountFiguresLine {

    private final UiContext ui;
    private final GetAccountFiguresServicePort service;
    private final Label line = new Label();
    private long request;

    public AccountFiguresLine(UiContext ui, GetAccountFiguresServicePort service) {
        this.ui = ui;
        this.service = service;
        line.getStyleClass().add("uk-muted");
        line.setWrapText(true);
        Nodes.show(line, false);
    }

    public Node node() {
        return line;
    }

    public void show(UUID accountId, int year) {
        long mine = ++request;
        Nodes.show(line, false);
        BackgroundCalls.run(ui.background(), ui.ui(), () -> service.getAccountFigures(accountId, year), figures -> {
            if (mine == request) {
                render(figures);
            }
        }, error -> {
            // An extra line: when it cannot be read the view stays as it is without it.
        });
    }

    private void render(Optional<AccountFigures> found) {
        found.ifPresent(figures -> {
            Messages messages = ui.messages();
            List<String> parts = new ArrayList<>();
            figures.averageBalance().ifPresent(average ->
                    parts.add(messages.get("account.figures.average", ui.formats().money(average))));
            figures.rates().forEach(rate -> {
                String percent = String.format(ui.formats().formatLocale(), "%.2f", rate.percent());
                parts.add(rate.detail().isEmpty() ? messages.get("account.figures.rate", percent)
                        : messages.get("account.figures.pocketRate", percent));
            });
            line.setText(messages.get("account.figures.asOf", ui.formats().date(figures.asOf()),
                    String.join("  ·  ", parts)));
            Nodes.show(line, true);
        });
    }
}
