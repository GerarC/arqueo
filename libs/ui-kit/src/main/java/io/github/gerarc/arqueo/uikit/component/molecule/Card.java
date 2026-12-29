package io.github.gerarc.arqueo.uikit.component.molecule;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.CardConstants.OPENABLE_CLASS;
import javafx.scene.layout.Pane;
import javafx.scene.input.MouseButton;
import javafx.scene.input.KeyCode;
import javafx.scene.Cursor;
import javafx.scene.AccessibleRole;
import io.github.gerarc.arqueo.uikit.component.atom.CardTitle;
import io.github.gerarc.arqueo.uikit.theme.Tone;
import javafx.scene.layout.GridPane;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.ListChangeListener;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.CardConstants.ACCENTED_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.CardConstants.ACTIONS_BELOW_WIDTH;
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
    private final GridPane header = new GridPane();
    private boolean stacked;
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
        header.setHgap(S);
        header.setVgap(S);
        GridPane.setHgrow(title, Priority.ALWAYS);
        header.getChildren().add(title);
        widthProperty().addListener((observable, previous, width) -> {
            boolean narrow = width.doubleValue() > 0 && width.doubleValue() < ACTIONS_BELOW_WIDTH;
            if (narrow != stacked) {
                stacked = narrow;
                placeHeader();
            }
        });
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
        placeHeader();
        return this;
    }

    /**
     * Makes the whole card open something (the movements behind a figure): with the mouse, a tap, Enter or Space.
     *
     * @param hint what a screen reader is told the card does
     */
    public Card opens(Runnable action, String hint) {
        getStyleClass().add(OPENABLE_CLASS);
        setCursor(Cursor.HAND);
        setFocusTraversable(true);
        setAccessibleRole(AccessibleRole.BUTTON);
        setAccessibleText(hint);
        markFigures(body);
        setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.isStillSincePress()) {
                action.run();
            }
        });
        setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.SPACE) {
                action.run();
                event.consume();
            }
        });
        return this;
    }

    private static void markFigures(Node node) {
        if (node instanceof Figure figure) {
            figure.markOpenable();
        } else if (node instanceof Pane pane) {
            pane.getChildren().forEach(Card::markFigures);
        }
    }

    public StringProperty titleProperty() {
        return title.textProperty();
    }

    public ObjectProperty<Tone> accentProperty() {
        return accent;
    }

    /** The actions sit at the end of the title line, or below the title when that line has no room for both. */
    private void placeHeader() {
        for (int index = 0; index < header.getChildren().size(); index++) {
            GridPane.setConstraints(header.getChildren().get(index), stacked ? 0 : index, stacked ? index : 0);
        }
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
