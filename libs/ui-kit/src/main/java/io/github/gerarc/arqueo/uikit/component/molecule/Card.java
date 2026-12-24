package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.component.atom.CardTitle;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.ListChangeListener;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.CardConstants.ACCENTED_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.CardConstants.BODY_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.CardConstants.HEADER_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.CardConstants.PLAIN_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.CardConstants.STYLE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.CardConstants.RAISED_CLASS;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * A ruled panel: an optional title over a hairline, then the content (no box around it). The header (title and
 * actions) appears as soon as the card has a title or an action, also when they are set after it is built. A card
 * with neither is a plain plate (a key figure). An optional {@link Tone} adds a coloured edge at the left.
 */
public final class Card extends VBox {

    private final CardTitle title = new CardTitle(null);
    private final VBox body = new VBox();
    private final HBox header = new HBox(S);
    private final ObjectProperty<Tone> accent = new SimpleObjectProperty<>(this, "accent");

    public Card(String titleText, Node content, Tone accentTone) {
        getStyleClass().add(STYLE_CLASS);
        title.setText(titleText);
        title.setWrapText(true);
        title.setMaxWidth(Double.MAX_VALUE);
        body.getStyleClass().add(BODY_CLASS);
        VBox.setVgrow(body, Priority.ALWAYS);
        header.getStyleClass().add(HEADER_CLASS);
        header.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(title, Priority.ALWAYS);
        header.getChildren().add(title);
        if (content != null) {
            body.getChildren().add(content);
        }
        getChildren().addAll(header, body);
        title.textProperty().addListener(observable -> refreshHeader());
        header.getChildren().addListener((ListChangeListener<Node>) change -> refreshHeader());
        refreshHeader();
        accent.addListener((observable, previous, current) -> {
            Tone.applyTo(this, current);
            getStyleClass().remove(ACCENTED_CLASS);
            if (current != null) {
                getStyleClass().add(ACCENTED_CLASS);
            }
        });
        accent.set(accentTone);
    }

    public Card(String titleText, Node content) {
        this(titleText, content, null);
    }

    /** Draws the card as a filled, lifted panel, for content that reads as an object of its own. */
    public Card raised() {
        getStyleClass().add(RAISED_CLASS);
        return this;
    }

    /** Puts a control (a link-like button, a menu) at the end of the title line. */
    public Card action(Node node) {
        header.getChildren().add(node);
        return this;
    }

    public StringProperty titleProperty() {
        return title.textProperty();
    }

    public ObjectProperty<Tone> accentProperty() {
        return accent;
    }

    private void refreshHeader() {
        boolean shown = !(title.getText() == null || title.getText().isBlank()) || header.getChildren().size() > 1;
        header.setVisible(shown);
        header.setManaged(shown);
        getStyleClass().remove(PLAIN_CLASS);
        if (!shown) {
            getStyleClass().add(PLAIN_CLASS);
        }
    }
}
