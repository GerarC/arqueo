package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.filters.controller.component;

import io.github.gerarc.arqueo.uikit.component.atom.CardTitle;
import io.github.gerarc.arqueo.uikit.component.atom.IconButton;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/** The title of the filter panel with the button that folds it. */
public final class FilterPanelHeader extends HBox {

    public FilterPanelHeader(String title, String collapseTooltip, Runnable collapse) {
        super(S);
        setAlignment(Pos.CENTER_LEFT);
        Label label = new CardTitle(title);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        IconButton fold = new IconButton(Icon.PANEL_RIGHT, collapseTooltip);
        fold.setOnAction(event -> collapse.run());
        getChildren().addAll(label, spacer, fold);
    }
}
