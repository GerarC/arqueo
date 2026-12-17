package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.component.atom.SectionTitle;
import javafx.beans.property.StringProperty;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.SectionConstants.STYLE_CLASS;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.M;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * A titled part of a page: a heading row (title on the left, optional actions on the right) over a body. It has no
 * box of its own; sections are told apart by spacing and a hairline, so several can follow each other without
 * boxes inside boxes.
 */
public final class Section extends VBox {

    private final SectionTitle title = new SectionTitle(null);
    private final HBox actions = new HBox(S);

    public Section(String titleText, Node body) {
        super(M);
        getStyleClass().add(STYLE_CLASS);
        title.setText(titleText);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        actions.setAlignment(Pos.CENTER_RIGHT);
        HBox heading = new HBox(S, title, spacer, actions);
        heading.setAlignment(Pos.CENTER_LEFT);
        getChildren().add(heading);
        if (body != null) {
            getChildren().add(body);
            VBox.setVgrow(body, Priority.ALWAYS);
        }
    }

    public StringProperty titleProperty() {
        return title.textProperty();
    }

    /** The nodes shown at the right end of the heading (an export menu, a toggle). */
    public ObservableList<Node> actions() {
        return actions.getChildren();
    }
}
