package io.github.gerarc.arqueo.uikit.component.molecule;

import javafx.beans.property.StringProperty;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.M;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.XS;

/** The top of a page: a title, an optional muted subtitle under it and a slot for the page's actions on the right. */
public final class PageHeader extends HBox {

    private final Label title = new Label();
    private final Label subtitle = new Label();
    private final HBox actions = new HBox(S);

    public PageHeader(String titleText, String subtitleText) {
        super(M);
        getStyleClass().add("uk-page-header");
        setAlignment(Pos.CENTER_LEFT);
        title.getStyleClass().add("uk-text-title");
        subtitle.getStyleClass().addAll("uk-muted", "uk-text-body");
        title.setText(titleText);
        VBox texts = new VBox(XS, title);
        if (subtitleText != null && !subtitleText.isBlank()) {
            subtitle.setText(subtitleText);
            texts.getChildren().add(subtitle);
        }
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        actions.setAlignment(Pos.CENTER_RIGHT);
        getChildren().addAll(texts, spacer, actions);
    }

    public PageHeader(String titleText) {
        this(titleText, null);
    }

    public StringProperty titleProperty() {
        return title.textProperty();
    }

    public StringProperty subtitleProperty() {
        return subtitle.textProperty();
    }

    /** The nodes shown at the right end (buttons, a toggle, a menu). */
    public ObservableList<Node> actions() {
        return actions.getChildren();
    }
}
