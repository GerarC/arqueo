package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.controller;

import io.github.gerarc.arqueo.uikit.component.organism.FormDialog;
import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.PanelPreference;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.presenter.PanelPresenter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.utils.PanelWidgets;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.plugins.utils.WidgetRenderer;
import io.github.gerarc.arqueo.pluginapi.domain.widget.model.BoundWidget;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Currency;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.utils.constants.PanelConstants.DEFAULT_SHOWN;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.panel.utils.constants.PanelConstants.GAP;

/**
 * "My panel": the widgets the user chose, one under the other, with a button to choose and order them. The widgets of
 * Arqueo and of the running plugins are offered together; a widget that is no longer there (its plugin stopped) is
 * skipped without losing the user's choice.
 */
public final class PanelController {

    private final Messages messages;
    private final PanelPresenter presenter;
    private final PanelPreference preference;
    private final Supplier<Window> owner;
    private final VBox cards = new VBox(GAP);
    private final ScrollPane root = new ScrollPane(cards);
    /** The currency of the global filter; null until there is one, before that the presenter gives the default. */
    private Currency selected;

    public PanelController(Messages messages, PanelPresenter presenter, PanelPreference preference,
            Supplier<Window> owner) {
        this.messages = messages;
        this.presenter = presenter;
        this.preference = preference;
        this.owner = owner;
        cards.setPadding(new javafx.geometry.Insets(GAP));
        root.setFitToWidth(true);
        root.getStyleClass().add("uk-page-scroll");
        // The content is taken again every time the view comes on screen: data and plugins change meanwhile.
        root.sceneProperty().addListener((observable, before, scene) -> {
            if (scene != null) {
                refresh();
            }
        });
        refresh();
    }

    public Node root() {
        return root;
    }

    /** The widgets of Arqueo follow the currency of the global filter; null when there is none to choose. */
    public void showCurrency(Currency currency) {
        if (Objects.equals(selected, currency)) {
            return;
        }
        selected = currency;
        // Off screen there is nothing to redraw: the content is taken again when the view comes back.
        if (root.getScene() != null) {
            refresh();
        }
    }

    /** Every widget that can be shown now, by id, in a stable order: Arqueo's own first. */
    private Map<String, BoundWidget> available() {
        Map<String, BoundWidget> all = new LinkedHashMap<>();
        Currency currency = selected != null ? selected : presenter.currency().get();
        PanelWidgets.builtIn(messages, currency, LocalDate.now(), presenter.data())
                .forEach(widget -> all.put(widget.id(), widget));
        presenter.pluginWidgets().get().forEach(widget -> all.putIfAbsent(widget.id(), widget));
        return all;
    }

    public void refresh() {
        Map<String, BoundWidget> available = available();
        cards.getChildren().clear();
        Button customize = new Button(messages.get("panel.customize"));
        customize.setOnAction(event -> customize(available));
        HBox bar = new HBox(GAP, new Label(messages.get("panel.title")), grow(), customize);
        bar.setAlignment(Pos.CENTER_LEFT);
        cards.getChildren().add(bar);
        List<String> shown = preference.shown(DEFAULT_SHOWN).stream().filter(available::containsKey).toList();
        if (shown.isEmpty()) {
            Label empty = new MutedLabel(messages.get("panel.empty"), true);
            cards.getChildren().add(empty);
            return;
        }
        shown.forEach(id -> cards.getChildren().add(WidgetRenderer.render(available.get(id))));
    }

    /** A list with a check box and up/down per widget; what is checked is shown, in the order of the list. */
    private void customize(Map<String, BoundWidget> available) {
        List<String> shown = new ArrayList<>(preference.shown(DEFAULT_SHOWN).stream().filter(available::containsKey).toList());
        List<String> order = new ArrayList<>(shown);
        available.keySet().stream().filter(id -> !order.contains(id)).forEach(order::add);
        VBox list = new VBox(6);
        Runnable[] redraw = new Runnable[1];
        redraw[0] = () -> {
            list.getChildren().clear();
            for (int i = 0; i < order.size(); i++) {
                String id = order.get(i);
                CheckBox box = new CheckBox(available.get(id).widget().title());
                box.setSelected(shown.contains(id));
                box.selectedProperty().addListener((o, before, now) -> {
                    if (now) {
                        shown.add(id);
                    } else {
                        shown.remove(id);
                    }
                });
                int index = i;
                Button up = new Button("\u2191");
                up.setDisable(i == 0);
                up.setOnAction(event -> {
                    java.util.Collections.swap(order, index, index - 1);
                    redraw[0].run();
                });
                Button down = new Button("\u2193");
                down.setDisable(i == order.size() - 1);
                down.setOnAction(event -> {
                    java.util.Collections.swap(order, index, index + 1);
                    redraw[0].run();
                });
                HBox.setHgrow(box, Priority.ALWAYS);
                box.setMaxWidth(Double.MAX_VALUE);
                HBox line = new HBox(6, box, up, down);
                line.setAlignment(Pos.CENTER_LEFT);
                list.getChildren().add(line);
            }
        };
        redraw[0].run();
        FormDialog dialog = new FormDialog(owner.get(), messages.get("panel.customize.title"));
        dialog.addBelow(list);
        dialog.setSubmitter((accepted, rejected) -> {
            // What is checked, in the order of the list.
            preference.saveShown(order.stream().filter(shown::contains).toList());
            accepted.run();
            refresh();
        });
        dialog.showAndWait();
    }

    private static Region grow() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }
}
