package io.github.gerarc.arqueo.uikit.component.molecule;

import io.github.gerarc.arqueo.uikit.component.atom.MutedLabel;
import io.github.gerarc.arqueo.uikit.util.icon.Icon;
import io.github.gerarc.arqueo.uikit.util.text.KitText;
import io.github.gerarc.arqueo.uikit.util.text.KitTexts;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.DropOverlayConstants.HINT_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.DropOverlayConstants.ICON_SIZE;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.DropOverlayConstants.MESSAGE_CLASS;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.DropOverlayConstants.REJECT;
import static io.github.gerarc.arqueo.uikit.component.molecule.utils.constants.DropOverlayConstants.STYLE_CLASS;
import static io.github.gerarc.arqueo.uikit.theme.utils.constants.SpacingConstants.S;

/**
 * A translucent message that covers a content node while files are dragged over the window: a "drop here" icon, the
 * message and, optionally, a line naming the kinds of file accepted. When the dragged files are of a kind the window
 * does not accept ({@link #setRejecting(boolean)}) it turns red and says so. It starts hidden, does not take mouse
 * events, and is shown or hidden by {@code FileDrop} (or by any caller).
 */
public final class DropOverlay extends StackPane {

    private final Label message = new Label();
    private final MutedLabel hint = new MutedLabel(null);
    private final StackPane iconSlot = new StackPane();
    private final String acceptText;

    public DropOverlay(String text) {
        getStyleClass().add(STYLE_CLASS);
        acceptText = text;
        message.setText(text);
        message.getStyleClass().add(MESSAGE_CLASS);
        message.setWrapText(true);
        message.setTextAlignment(TextAlignment.CENTER);
        hint.getStyleClass().add(HINT_CLASS);
        hint.setVisible(false);
        hint.setManaged(false);
        setIcon(Icon.DOWNLOAD);
        VBox box = new VBox(S, iconSlot, message, hint);
        box.setAlignment(Pos.CENTER);
        setAlignment(Pos.CENTER);
        getChildren().add(box);
        setMouseTransparent(true);
        setVisible(false);
    }

    /** Names the kinds of file that are accepted (shown under the message); null or blank hides the line. */
    public void setHint(String text) {
        boolean shown = text != null && !text.isBlank();
        hint.setText(shown ? text : "");
        hint.setVisible(shown);
        hint.setManaged(shown);
    }

    /** Switches between the "drop here" look and the "not accepted" look. */
    public void setRejecting(boolean rejecting) {
        pseudoClassStateChanged(REJECT, rejecting);
        message.setText(rejecting ? KitTexts.get(KitText.DROP_REJECTED) : acceptText);
        setIcon(rejecting ? Icon.ERROR : Icon.DOWNLOAD);
    }

    /** Stacks the overlay over the content and returns the stack, to be used instead of the content. */
    public StackPane over(Node content) {
        return new StackPane(content, this);
    }

    private void setIcon(Icon icon) {
        iconSlot.getChildren().setAll(icon.node(ICON_SIZE));
    }
}
