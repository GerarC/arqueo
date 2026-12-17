package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import javafx.beans.binding.Bindings;
import javafx.beans.property.StringProperty;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.PageHeaderConstants.STYLE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.PageHeaderConstants.SUBTITLE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.PageHeaderConstants.TITLE_CLASS;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.M;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.XS;

/**
 * The top of a page: a title, a muted subtitle under it (shown only while it has text, also when set later) and a
 * slot for the page's actions on the right.
 */
public final class PageHeader extends HBox {

    private final Label title = new Label();
    private final MutedLabel subtitle = new MutedLabel(null);
    private final HBox actions = new HBox(S);

    public PageHeader(String titleText, String subtitleText) {
        super(M);
        getStyleClass().add(STYLE_CLASS);
        setAlignment(Pos.CENTER_LEFT);
        title.getStyleClass().add(TITLE_CLASS);
        subtitle.getStyleClass().add(SUBTITLE_CLASS);
        title.setText(titleText);
        subtitle.setText(subtitleText);
        subtitle.visibleProperty().bind(Bindings.createBooleanBinding(
                () -> subtitle.getText() != null && !subtitle.getText().isBlank(), subtitle.textProperty()));
        subtitle.managedProperty().bind(subtitle.visibleProperty());
        VBox texts = new VBox(XS, title, subtitle);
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
